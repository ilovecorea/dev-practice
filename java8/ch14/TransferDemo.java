import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// 이체의 출금과 입금을 한 트랜잭션으로 묶지 않으면,
// 입금이 실패해도 출금만 반영된다.
public class TransferDemo {

    static void update(Connection con, String accountNo, long delta)
            throws SQLException {
        String sql = "UPDATE account SET balance = balance + ?"
                + " WHERE account_no = ? AND closed_at IS NULL";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, delta);
            ps.setString(2, accountNo);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("처리할 수 없는 계좌: " + accountNo);
            }
        }
    }

    // autoCommit 이 true 인 기본 상태에서 이체한다.
    static void transferAutoCommit(Connection con, String from, String to,
            long amount) throws SQLException {
        update(con, from, -amount);
        update(con, to, amount);
    }

    // 출금과 입금을 한 트랜잭션으로 묶는다.
    static void transfer(Connection con, String from, String to, long amount)
            throws SQLException {
        boolean oldAutoCommit = con.getAutoCommit();
        con.setAutoCommit(false);
        try {
            update(con, from, -amount);
            update(con, to, amount);
            con.commit();
        } catch (SQLException | RuntimeException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(oldAutoCommit);
        }
    }

    static String balances(Connection con) throws SQLException {
        StringBuilder sb = new StringBuilder();
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT account_no, balance FROM account ORDER BY account_no");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                sb.append(rs.getString(1)).append('=')
                        .append(rs.getLong(2)).append(' ');
            }
        }
        return sb.toString().trim();
    }

    public static void main(String[] args) throws SQLException {
        try (Connection con = Db.connect()) {
            System.out.println("처음: " + balances(con));
            try {
                // 110-003 은 해지한 계좌
                transferAutoCommit(con, "110-001", "110-003", 30000);
            } catch (SQLException e) {
                System.out.println("autoCommit: " + e.getMessage());
            }
            System.out.println("autoCommit 뒤: " + balances(con));
            try {
                transfer(con, "110-002", "110-003", 30000);
            } catch (SQLException e) {
                System.out.println("트랜잭션: " + e.getMessage());
            }
            System.out.println("트랜잭션 뒤: " + balances(con));
            transfer(con, "110-002", "110-001", 30000);
            System.out.println("정상 이체 뒤: " + balances(con));
            try {
                // 잔액 20000 에서 30000 출금
                transfer(con, "110-002", "110-001", 30000);
            } catch (SQLException e) {
                System.out.println("잔액 부족: " + e.getMessage().split("\n")[0]);
            }
            System.out.println("마지막: " + balances(con));
        }
    }
}
