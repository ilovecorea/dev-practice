import java.sql.*;
import java.util.*;

// 7편: JDBC 설정에 따라 대량 조회와 대량 입력의 시간, DB와 주고받은 횟수가 어떻게 달라지는지 측정한다.
// 측정이 끝나면 이 세션의 통계(V$MYSTAT)와 대기 이벤트(V$SESSION_EVENT)에서 늘어난 값을 출력한다.
// 사용법(perf-practice 폴더에서, 실습 네트워크 안의 컨테이너로 실행):
//   docker run --rm --network perf-practice_default -v "$PWD":/w -w /w eclipse-temurin:25-jdk \
//     java -cp build/jdbc/ojdbc17.jar bench/JdbcBench.java <명령> [값...]
// 명령:
//   fetch <fetch size> <건수>          transfer_log를 transfer_id 순서로 앞에서부터 <건수>만큼 읽는다
//   insert <배치 크기> <커밋 주기> <건수>  bench_log에 <건수>를 넣는다. 배치 크기 1은 한 건씩 실행한다
//   literal <건수> / bind <건수>        잔액 조회 SQL을 리터럴 값 또는 바인드 변수로 <건수>번 실행한다
public class JdbcBench {
    static final String URL = "jdbc:oracle:thin:@//oracle:1521/ORCLPDB1";
    static final String[] STATS = {"SQL*Net roundtrips to/from client", "user commits", "parse count (hard)",
            "parse count (total)", "redo size", "CPU used by this session"};

    public static void main(String[] args) throws Exception {
        try (Connection con = DriverManager.getConnection(URL, "perf", "perf123")) {
            con.setAutoCommit(false);
            Map<String, Long> before = stats(con);
            long start = System.nanoTime();
            String result = switch (args[0]) {
                case "fetch" -> fetch(con, Integer.parseInt(args[1]), Integer.parseInt(args[2]));
                case "insert" -> insert(con, Integer.parseInt(args[1]), Integer.parseInt(args[2]), Integer.parseInt(args[3]));
                case "literal" -> query(con, false, Integer.parseInt(args[1]));
                case "bind" -> query(con, true, Integer.parseInt(args[1]));
                default -> throw new IllegalArgumentException(args[0]);
            };
            double ms = (System.nanoTime() - start) / 1e6;
            Map<String, Long> after = stats(con);
            System.out.printf("%s %s: %s, 걸린 시간 %.0f ms%n", args[0], String.join(" ", Arrays.copyOfRange(args, 1, args.length)), result, ms);
            for (String name : after.keySet()) {
                long diff = after.get(name) - before.getOrDefault(name, 0L);
                if (diff != 0) System.out.printf("  %-36s %,d%n", name, diff);
            }
        }
    }

    // 조회: fetch size만큼 행을 한 번에 받아 오며 <건수>를 끝까지 읽는다.
    static String fetch(Connection con, int fetchSize, int rows) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT transfer_id, from_account, to_account, amount, created_at FROM transfer_log "
                        + "ORDER BY transfer_id FETCH FIRST ? ROWS ONLY")) {
            ps.setFetchSize(fetchSize);
            ps.setInt(1, rows);
            long n = 0, sum = 0;
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) { n++; sum += rs.getLong(4); }
            }
            return String.format("%,d건 읽음(금액 합계 %,d)", n, sum);
        }
    }

    // 입력: 배치 크기만큼 모아 한 번에 보내고, 커밋 주기만큼 넣을 때마다 커밋한다.
    static String insert(Connection con, int batchSize, int commitEvery, int rows) throws SQLException {
        try (Statement st = con.createStatement()) {
            st.execute("TRUNCATE TABLE bench_log");
        }
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO bench_log (log_id, account_no, amount) VALUES (?, ?, ?)")) {
            for (int i = 1; i <= rows; i++) {
                ps.setInt(1, i);
                ps.setString(2, String.format("A%09d", (i - 1) % 100000 + 1));
                ps.setLong(3, 1000);
                if (batchSize == 1) {
                    ps.executeUpdate();
                } else {
                    ps.addBatch();
                    if (i % batchSize == 0 || i == rows) ps.executeBatch();
                }
                if (i % commitEvery == 0) con.commit();
            }
            con.commit();
        }
        return String.format("%,d건 입력", rows);
    }

    // 조회 반복: 리터럴은 계좌 번호를 SQL 문자열에 넣고, 바인드는 ? 자리에 값만 바꿔 넣는다.
    static String query(Connection con, boolean bind, int count) throws SQLException {
        Random random = new Random(1);
        long found = 0;
        if (bind) {
            try (PreparedStatement ps = con.prepareStatement("SELECT balance FROM account WHERE account_no = ?")) {
                for (int i = 0; i < count; i++) {
                    ps.setString(1, String.format("A%09d", random.nextInt(100000) + 1));
                    try (ResultSet rs = ps.executeQuery()) { if (rs.next()) found++; }
                }
            }
        } else {
            try (Statement st = con.createStatement()) {
                for (int i = 0; i < count; i++) {
                    String no = String.format("A%09d", random.nextInt(100000) + 1);
                    try (ResultSet rs = st.executeQuery("SELECT balance FROM account WHERE account_no = '" + no + "'")) {
                        if (rs.next()) found++;
                    }
                }
            }
        }
        return String.format("%,d번 조회(%,d건 찾음)", count, found);
    }

    // 이 세션의 누적 통계와 커밋 대기(log file sync) 횟수. 이 조회 자체도 DB와 몇 번 주고받으므로 결과에 몇 회가 더해진다
    static Map<String, Long> stats(Connection con) throws SQLException {
        Map<String, Long> m = new LinkedHashMap<>();
        String in = String.join(",", Collections.nCopies(STATS.length, "?"));
        try (PreparedStatement ps = con.prepareStatement("SELECT n.name, s.value FROM v$mystat s "
                + "JOIN v$statname n ON n.statistic# = s.statistic# WHERE n.name IN (" + in + ")")) {
            for (int i = 0; i < STATS.length; i++) ps.setString(i + 1, STATS[i]);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) m.put(rs.getString(1), rs.getLong(2)); }
        }
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT total_waits, time_waited_micro FROM v$session_event "
                        + "WHERE sid = SYS_CONTEXT('USERENV', 'SID') AND event = 'log file sync'")) {
            try (ResultSet rs = ps.executeQuery()) {
                m.put("log file sync 대기 횟수", rs.next() ? rs.getLong(1) : 0L);
            }
        }
        return m;
    }
}
