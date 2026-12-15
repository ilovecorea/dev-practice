package com.example.deposit.txn;

import com.example.deposit.account.DepositException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.ZoneId;
import javax.sql.DataSource;

/** 거래 취소와 정정을 여러 경우로 실행하고 거래 내역을 출력한다. */
public class CancelDemo {

    public static void main(String[] args) throws Exception {
        DataSource ds = TxnDemo.dataSource();
        TransactionService txn = new TransactionService(ds);
        CancelService cancel = new CancelService(ds);
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));
        String acct = args.length > 0 ? args[0] : "10100000016";

        TxnResult d1 = run("1. 입금 50,000원", () -> txn.deposit(new TxnRequest(acct, 50_000, "01", "현금입금", today)));
        TxnResult c1 = run("2. 1번 입금을 취소", () -> cancel.cancel(d1.txnNo(), "01", today));
        run("3. 1번 입금을 다시 취소", () -> cancel.cancel(d1.txnNo(), "01", today));
        run("4. 2번 취소를 다시 취소", () -> cancel.cancel(c1.txnNo(), "01", today));
        run("5. 1번 입금을 다음 영업일에 취소", () -> cancel.cancel(d1.txnNo(), "01", today.plusDays(1)));
        TxnResult d2 = run("6. 입금 30,000원", () -> txn.deposit(new TxnRequest(acct, 30_000, "01", "현금입금", today)));
        run("7. 출금 90,000원", () -> txn.withdraw(new TxnRequest(acct, 90_000, "01", "현금출금", today)));
        run("8. 6번 입금을 취소", () -> cancel.cancel(d2.txnNo(), "01", today));
        TxnResult d3 = run("9. 입금 10,000원(1,000원을 잘못 입력)", () -> txn.deposit(new TxnRequest(acct, 10_000, "01", "현금입금", today)));
        run("10. 9번 입금을 1,000원으로 정정", () -> cancel.correct(d3.txnNo(), 1_000, "01", today));

        printHistory(ds, acct);
    }

    interface Call {
        TxnResult call();
    }

    private static TxnResult run(String title, Call call) {
        try {
            TxnResult r = call.call();
            System.out.printf("%s -> 거래번호 %d, 순번 %d, 잔액 %,d원%n", title, r.txnNo(), r.txnSeq(), r.balanceAfter());
            return r;
        } catch (DepositException e) {
            System.out.printf("%s -> 거절 [%s] %s%n", title, e.code(), e.getMessage());
            return null;
        }
    }

    private static void printHistory(DataSource ds, String accountNo) throws Exception {
        String sql = """
                SELECT txn_seq, txn_no, txn_type, amount, balance_after, memo, org_txn_no
                  FROM txn_history
                 WHERE account_no = ?
                 ORDER BY txn_seq
                """;
        System.out.println();
        System.out.println("계좌 " + accountNo + " 거래 내역");
        System.out.println("순번 거래번호        금액        잔액 원거래 구분 / 적요");
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long org = rs.getLong(7);
                    String orgNo = rs.wasNull() ? "" : String.valueOf(org);
                    System.out.printf("%4d %8d %,11d %,11d %6s %s / %s%n",
                            rs.getInt(1), rs.getLong(2), rs.getLong(4), rs.getLong(5), orgNo,
                            TxnType.of(rs.getString(3)).label(), rs.getString(6));
                }
            }
        }
    }
}
