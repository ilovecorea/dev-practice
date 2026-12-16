import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// 거래 내역을 JDBC로 읽어 배치 INSERT로 옮긴다.
// 사용: java -cp lib/ojdbc17-23.26.4.0.0.jar java/TrxMigrate.java <배치 크기> [최대 건수]
public class TrxMigrate {
    public static void main(String[] args) throws SQLException {
        int batchSize = Integer.parseInt(args[0]);
        long limit = args.length > 1 ? Long.parseLong(args[1]) : Long.MAX_VALUE;
        String url = "jdbc:oracle:thin:@localhost:1521/FREEPDB1";
        String select = "SELECT account_no, seq, transacted_at, type, amount, balance_after, cancelled FROM v_trx_src";
        String insert = "INSERT INTO account_transaction (account_no, seq, transacted_at, type, amount, balance_after, cancelled)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DriverManager.getConnection(url, "tobe", "tobe123")) {
            try (Statement st = con.createStatement()) {
                st.execute("TRUNCATE TABLE account_transaction");
            }
            con.setAutoCommit(false);
            long start = System.nanoTime();
            long count = 0;
            try (PreparedStatement sel = con.prepareStatement(select);
                 PreparedStatement ins = con.prepareStatement(insert)) {
                sel.setFetchSize(1000);
                try (ResultSet rs = sel.executeQuery()) {
                    while (count < limit && rs.next()) {
                        ins.setString(1, rs.getString(1));
                        ins.setLong(2, rs.getLong(2));
                        ins.setTimestamp(3, rs.getTimestamp(3));
                        ins.setString(4, rs.getString(4));
                        ins.setLong(5, rs.getLong(5));
                        ins.setLong(6, rs.getLong(6));
                        ins.setString(7, rs.getString(7));
                        ins.addBatch();
                        count++;
                        if (count % batchSize == 0) {
                            ins.executeBatch();
                        }
                    }
                    ins.executeBatch();
                }
            }
            con.commit();
            System.out.printf("batch=%d rows=%d elapsed=%.1fs%n", batchSize, count, (System.nanoTime() - start) / 1e9);
        }
    }
}
