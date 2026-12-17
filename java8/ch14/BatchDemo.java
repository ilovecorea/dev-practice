import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// 여러 행을 넣을 때는 addBatch 로 모아 보내고,
// 많은 행을 읽을 때는 fetchSize 를 늘린다.
public class BatchDemo {

    static final int ROWS = 5000;

    static long insertOneByOne(Connection con) throws SQLException {
        long start = System.nanoTime();
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO tx_log (account_no, amount, memo) VALUES (?, ?, ?)")) {
            for (int i = 0; i < ROWS; i++) {
                ps.setString(1, "110-001");
                ps.setLong(2, i);
                ps.setString(3, "건별");
                ps.executeUpdate();
            }
        }
        con.commit();
        return (System.nanoTime() - start) / 1_000_000;
    }

    static long insertBatch(Connection con) throws SQLException {
        long start = System.nanoTime();
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO tx_log (account_no, amount, memo) VALUES (?, ?, ?)")) {
            for (int i = 0; i < ROWS; i++) {
                ps.setString(1, "110-001");
                ps.setLong(2, i);
                ps.setString(3, "일괄");
                ps.addBatch();
                if ((i + 1) % 1000 == 0) {
                    ps.executeBatch();              // 1000건마다 한 번에 보낸다
                }
            }
            ps.executeBatch();
        }
        con.commit();
        return (System.nanoTime() - start) / 1_000_000;
    }

    static String readAll(Connection con, int fetchSize) throws SQLException {
        long start = System.nanoTime();
        int rows = 0;
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT tx_id, amount, memo FROM tx_log")) {
            if (fetchSize > 0) {
                ps.setFetchSize(fetchSize);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows++;
                }
                return "fetchSize " + rs.getFetchSize() + ": " + rows + "행, "
                        + (System.nanoTime() - start) / 1_000_000 + "ms";
            }
        }
    }

    public static void main(String[] args) throws SQLException {
        try (Connection con = Db.connect()) {
            con.setAutoCommit(false);
            try (Statement st = con.createStatement()) {
                st.executeUpdate("DELETE FROM tx_log");
            }
            con.commit();
            System.out.println("건별 INSERT " + ROWS + "건: "
                    + insertOneByOne(con) + "ms");
            System.out.println("일괄 INSERT " + ROWS + "건: "
                    + insertBatch(con) + "ms");
            // 첫 조회의 준비 시간을 빼려고 한 번 읽어 둔다
            readAll(con, 0);
            System.out.println(readAll(con, 10));
            System.out.println(readAll(con, 0));
            System.out.println(readAll(con, 1000));
        }
    }
}
