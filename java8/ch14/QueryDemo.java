import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

// PreparedStatement 로 조회하고, NULL 과 날짜 값을 읽는다.
// 문자열을 이어 붙인 SQL 과 결과를 비교한다.
public class QueryDemo {

    static void findByOwner(Connection con, String owner) throws SQLException {
        String sql = "SELECT account_no, balance, closed_at FROM account"
                + " WHERE owner = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, owner);
            try (ResultSet rs = ps.executeQuery()) {
                int rows = 0;
                while (rs.next()) {
                    rows++;
                    BigDecimal balance = rs.getBigDecimal("balance");
                    LocalDate closed = rs.getObject("closed_at", LocalDate.class);
                    System.out.println("  " + rs.getString("account_no")
                            + " 잔액 " + balance + " 해지일 " + closed);
                }
                System.out.println("  PreparedStatement(" + owner + "): "
                        + rows + "건");
            }
        }
    }

    static void findByOwnerConcat(Connection con, String owner)
            throws SQLException {
        String sql = "SELECT account_no FROM account WHERE owner = '" + owner + "'";
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            int rows = 0;
            while (rs.next()) {
                rows++;
            }
            System.out.println("  문자열 연결(" + owner + "): " + rows + "건");
        }
    }

    static void readNull(Connection con) throws SQLException {
        String sql = "SELECT balance,"
                + " (SELECT MAX(amount) FROM tx_log) AS last_amount"
                + " FROM account WHERE account_no = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "110-001");
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                long last = rs.getLong("last_amount");
                System.out.println("  getLong = " + last
                        + ", wasNull = " + rs.wasNull()
                        + ", getObject = " + rs.getObject("last_amount"));
            }
        }
    }

    public static void main(String[] args) throws SQLException {
        try (Connection con = Db.connect()) {
            System.out.println("== 이름으로 조회");
            findByOwner(con, "박지훈");
            String attack = "x' OR '1'='1";
            findByOwner(con, attack);
            findByOwnerConcat(con, attack);
            System.out.println("== NULL 읽기");
            readNull(con);
        }
    }
}
