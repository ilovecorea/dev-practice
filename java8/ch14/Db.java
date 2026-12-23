import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// 접속 정보를 한곳에 둔다. 값은 시스템 속성으로 바꿀 수 있다.
public final class Db {

    static final String URL = System.getProperty("db.url",
            "jdbc:oracle:thin:@//localhost:1581/ORCLPDB1");
    static final String USER = System.getProperty("db.user", "bank");
    static final String PASSWORD = System.getProperty("db.password", "bank");

    private Db() {
    }

    static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
