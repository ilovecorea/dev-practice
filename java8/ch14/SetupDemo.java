import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

// 실습용 테이블을 다시 만들고 계좌 세 개를 넣는다.
public class SetupDemo {

    public static void main(String[] args) throws SQLException {
        String[] ddl = {
            "CREATE TABLE account (" +
            "  account_no VARCHAR2(20) PRIMARY KEY," +
            "  owner      VARCHAR2(50) NOT NULL," +
            "  balance    NUMBER(15) NOT NULL" +
            "    CONSTRAINT ck_account_balance CHECK (balance >= 0)," +
            "  closed_at  DATE)",
            "CREATE TABLE tx_log (" +
            "  tx_id      NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY," +
            "  account_no VARCHAR2(20) NOT NULL REFERENCES account," +
            "  amount     NUMBER(15) NOT NULL," +
            "  memo       VARCHAR2(100))",
            "INSERT INTO account VALUES ('110-001', '김민수', 100000, NULL)",
            "INSERT INTO account VALUES ('110-002', '이서연', 50000, NULL)",
            "INSERT INTO account VALUES ('110-003', '박지훈', 0, DATE '2026-06-30')"
        };
        try (Connection con = Db.connect(); Statement st = con.createStatement()) {
            for (String table : new String[] {"tx_log", "account"}) {
                try {
                    st.executeUpdate("DROP TABLE " + table + " PURGE");
                } catch (SQLException ignored) {
                    // 처음 실행하면 테이블이 없어 ORA-00942 가 발생한다
                }
            }
            for (String sql : ddl) {
                st.executeUpdate(sql);
            }
            System.out.println("드라이버 = " + con.getMetaData().getDriverVersion()
                    + ", DB = "
                    + con.getMetaData().getDatabaseProductVersion().split("\n")[0]);
            System.out.println("autoCommit = " + con.getAutoCommit());
        }
    }
}
