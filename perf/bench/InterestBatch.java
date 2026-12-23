import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

// 8편: 예금 계좌 100만 개의 이자를 결산하는 배치. 처리 방식, 청크 크기, 스레드 수에 따라 걸리는 시간을 측정한다.
// 계좌마다 이자 = 잔액 × 연이율 × 91일 ÷ 365(원 미만 버림)를 계산해 잔액에 더하고, 이자 내역을 남긴다.
// 사용법(perf-practice 폴더에서, 실습 네트워크 안의 컨테이너로 실행):
//   docker run --rm --cpus 2 --network perf-practice_default -v "$PWD":/w -w /w eclipse-temurin:25-jdk \
//     java -cp build/jdbc/ojdbc17.jar bench/InterestBatch.java <방식> [값...]
// 방식:
//   row <커밋 주기> [처리할 건수]     한 건씩 UPDATE와 INSERT를 실행하고, <커밋 주기>건마다 커밋한다.
//                                    처리할 건수를 주면 그만큼만 처리한다(느린 방식을 일부만 측정할 때)
//   chunk <청크 크기> [스레드 수] [멈출 건수]
//                                    <청크 크기>건씩 읽어 JDBC 배치로 보내고 청크마다 커밋한다.
//                                    스레드 수만큼 계좌 번호 범위를 나눠 동시에 처리한다.
//                                    멈출 건수를 주면 그만큼 처리한 뒤 일부러 실패한다(재시작 실습)
//   sql                              UPDATE 한 문장과 INSERT 한 문장으로 처리한다
public class InterestBatch {
    static final String URL = "jdbc:oracle:thin:@//oracle:1521/ORCLPDB1";
    static final String BASE_DATE = "2026-12-31";   // 결산 기준일
    static final AtomicLong done = new AtomicLong();

    public static void main(String[] args) throws Exception {
        long start = System.nanoTime();
        switch (args[0]) {
            case "row" -> row(Integer.parseInt(args[1]), args.length > 2 ? Long.parseLong(args[2]) : Long.MAX_VALUE);
            case "chunk" -> chunk(Integer.parseInt(args[1]), args.length > 2 ? Integer.parseInt(args[2]) : 1,
                    args.length > 3 ? Long.parseLong(args[3]) : Long.MAX_VALUE);
            case "sql" -> sql();
            default -> throw new IllegalArgumentException(args[0]);
        }
        double sec = (System.nanoTime() - start) / 1e9;
        System.out.printf("%s: %,d건, %.1f초, 초당 %,.0f건%n", String.join(" ", args), done.get(), sec, done.get() / sec);
    }

    static Connection connect() throws SQLException {
        Connection con = DriverManager.getConnection(URL, "perf", "perf123");
        con.setAutoCommit(false);
        return con;
    }

    static final String UPDATE = "UPDATE deposit SET balance = balance + ?, last_interest_date = DATE '" + BASE_DATE + "' "
            + "WHERE account_no = ?";
    static final String INSERT = "INSERT INTO interest_log (account_no, base_date, interest) VALUES (?, DATE '" + BASE_DATE + "', ?)";

    // 금액 계산에 double을 쓰면 0.025 같은 이율이 정확히 표현되지 않아 원 단위가 어긋날 수 있으므로 BigDecimal을 쓴다.
    static final BigDecimal DAYS = BigDecimal.valueOf(91), YEAR = BigDecimal.valueOf(365);

    static long interest(BigDecimal balance, BigDecimal rate) {
        return balance.multiply(rate).multiply(DAYS).divide(YEAR, 0, RoundingMode.FLOOR).longValueExact();
    }

    // 방식 1: 커서 하나로 모든 계좌를 읽으며 한 건씩 처리한다.
    static void row(int commitEvery, long limit) throws SQLException {
        try (Connection con = connect();
             PreparedStatement sel = con.prepareStatement("SELECT account_no, balance, rate FROM deposit "
                     + "WHERE last_interest_date < DATE '" + BASE_DATE + "' ORDER BY account_no");
             PreparedStatement upd = con.prepareStatement(UPDATE);
             PreparedStatement ins = con.prepareStatement(INSERT)) {
            sel.setFetchSize(1000);
            try (ResultSet rs = sel.executeQuery()) {
                while (done.get() < limit && rs.next()) {
                    long amount = interest(rs.getBigDecimal(2), rs.getBigDecimal(3));
                    upd.setLong(1, amount);
                    upd.setString(2, rs.getString(1));
                    upd.executeUpdate();
                    ins.setString(1, rs.getString(1));
                    ins.setLong(2, amount);
                    ins.executeUpdate();
                    if (done.incrementAndGet() % commitEvery == 0) con.commit();
                }
            }
            con.commit();
        }
    }

    // 방식 2: 계좌 번호 범위를 스레드 수만큼 나누고, 스레드마다 청크 단위로 읽고 쓰고 커밋한다.
    static void chunk(int size, int threads, long stopAt) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        List<Future<?>> futures = new ArrayList<>();
        int per = 1_000_000 / threads;
        for (int t = 0; t < threads; t++) {
            String from = String.format("D%09d", t * per);           // 이 범위의 첫 계좌 번호보다 작은 값
            String to = String.format("D%09d", (t + 1) * per);       // 이 범위의 마지막 계좌 번호
            futures.add(pool.submit(() -> { chunkRange(size, from, to, stopAt); return null; }));
        }
        try {
            for (Future<?> f : futures) f.get();                   // 한 스레드라도 실패하면 여기서 예외가 난다
        } finally {
            pool.shutdownNow();                                     // 남은 스레드를 멈춰야 프로그램이 끝난다
        }
    }

    static void chunkRange(int size, String from, String to, long stopAt) throws SQLException {
        try (Connection con = connect();
             PreparedStatement sel = con.prepareStatement("SELECT account_no, balance, rate FROM deposit "
                     + "WHERE account_no > ? AND account_no <= ? AND last_interest_date < DATE '" + BASE_DATE + "' "
                     + "ORDER BY account_no FETCH FIRST ? ROWS ONLY");
             PreparedStatement upd = con.prepareStatement(UPDATE);
             PreparedStatement ins = con.prepareStatement(INSERT)) {
            sel.setFetchSize(Math.min(size, 1000));
            String last = from;
            while (true) {
                sel.setString(1, last);
                sel.setString(2, to);
                sel.setInt(3, size);
                int n = 0;
                try (ResultSet rs = sel.executeQuery()) {
                    while (rs.next()) {
                        long amount = interest(rs.getBigDecimal(2), rs.getBigDecimal(3));
                        last = rs.getString(1);
                        upd.setLong(1, amount);
                        upd.setString(2, last);
                        upd.addBatch();
                        ins.setString(1, last);
                        ins.setLong(2, amount);
                        ins.addBatch();
                        n++;
                    }
                }
                if (n == 0) break;
                try {
                    ins.executeBatch();                          // 기본 키가 있는 이자 내역을 먼저 넣어, 이미 결산한 계좌면 여기서 실패한다
                    upd.executeBatch();
                    con.commit();                                // 청크 하나가 트랜잭션 하나다
                } catch (SQLException e) {
                    con.rollback();                              // 롤백하지 않고 연결을 닫으면 Oracle JDBC는 커밋한다
                    throw e;
                }
                if (done.addAndGet(n) >= stopAt) throw new IllegalStateException("멈출 건수에 도달해 일부러 실패: " + done.get());
            }
        }
    }

    // 방식 3: SQL 두 문장으로 처리한다. 이자 내역을 먼저 넣고, 그 값으로 잔액을 고친다.
    static void sql() throws SQLException {
        try (Connection con = connect(); Statement st = con.createStatement()) {
            int n = st.executeUpdate("INSERT INTO interest_log (account_no, base_date, interest) "
                    + "SELECT account_no, DATE '" + BASE_DATE + "', FLOOR(balance * rate * 91 / 365) FROM deposit "
                    + "WHERE last_interest_date < DATE '" + BASE_DATE + "'");
            st.executeUpdate("UPDATE deposit d SET balance = balance + (SELECT interest FROM interest_log l "
                    + "WHERE l.account_no = d.account_no AND l.base_date = DATE '" + BASE_DATE + "'), "
                    + "last_interest_date = DATE '" + BASE_DATE + "' WHERE last_interest_date < DATE '" + BASE_DATE + "'");
            con.commit();
            done.set(n);
        }
    }
}
