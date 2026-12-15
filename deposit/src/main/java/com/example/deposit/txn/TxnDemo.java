package com.example.deposit.txn;

import com.example.deposit.account.DepositException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.ZoneId;
import oracle.jdbc.pool.OracleDataSource;

/** 입금과 출금 거래를 여러 경우로 실행하고 거래 내역을 출력한다. */
public class TxnDemo {

    public static void main(String[] args) throws Exception {
        OracleDataSource ds = dataSource();
        TransactionService service = new TransactionService(ds);
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));
        String savings = args.length > 0 ? args[0] : "10100000016";
        String term = args.length > 1 ? args[1] : "20100000023";

        run("1. 창구 입금 100,000원", () -> service.deposit(new TxnRequest(savings, 100_000, "01", "현금입금", today)));
        run("2. 자동화기기 출금 30,000원", () -> service.withdraw(new TxnRequest(savings, 30_000, "02", "ATM출금", today)));
        run("3. 인터넷뱅킹 출금 100,000원", () -> service.withdraw(new TxnRequest(savings, 100_000, "03", "이체출금", today)));
        run("4. 0원 입금", () -> service.deposit(new TxnRequest(savings, 0, "01", "현금입금", today)));
        run("5. 정기예금 출금", () -> service.withdraw(new TxnRequest(term, 10_000, "01", "현금출금", today)));
        run("6. 계좌번호 오타", () -> service.deposit(new TxnRequest("10100000017", 10_000, "01", "현금입금", today)));

        printHistory(ds, savings);
    }

    public static OracleDataSource dataSource() throws Exception {
        OracleDataSource ds = new OracleDataSource();
        ds.setURL(System.getenv().getOrDefault("DB_URL", "jdbc:oracle:thin:@//localhost:1521/FREEPDB1"));
        ds.setUser(System.getenv().getOrDefault("DB_USER", "deposit"));
        ds.setPassword(System.getenv().getOrDefault("DB_PASSWORD", "deposit123"));
        return ds;
    }

    interface Call {
        TxnResult call();
    }

    private static void run(String title, Call call) {
        try {
            TxnResult r = call.call();
            System.out.printf("%s -> 거래번호 %d, 순번 %d, 잔액 %,d원%n", title, r.txnNo(), r.txnSeq(), r.balanceAfter());
        } catch (DepositException e) {
            System.out.printf("%s -> 거절 [%s] %s%n", title, e.code(), e.getMessage());
        }
    }

    private static void printHistory(OracleDataSource ds, String accountNo) throws Exception {
        String sql = """
                SELECT txn_seq, biz_date, DECODE(txn_type, '10', '입금', '20', '출금'),
                       amount, balance_after,
                       DECODE(channel, '01', '창구', '02', '자동화기기', '03', '인터넷뱅킹'), memo
                  FROM txn_history
                 WHERE account_no = ?
                 ORDER BY txn_seq
                """;
        System.out.println();
        System.out.println("계좌 " + accountNo + " 거래 내역");
        System.out.println("순번 영업일     구분        금액        잔액 채널 / 적요");
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    System.out.printf("%4d %s %s %,11d %,11d %s / %s%n",
                            rs.getInt(1), rs.getDate(2), rs.getString(3), rs.getLong(4),
                            rs.getLong(5), rs.getString(6), rs.getString(7));
                }
            }
        }
    }
}
