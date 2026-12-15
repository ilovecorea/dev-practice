package com.example.deposit.settle;

import com.example.deposit.account.AccountOpenService;
import com.example.deposit.account.DepositException;
import com.example.deposit.account.OpenAccountRequest;
import com.example.deposit.account.RealNameCrypto;
import com.example.deposit.txn.TransactionService;
import com.example.deposit.txn.TxnDemo;
import com.example.deposit.txn.TxnRequest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.Month;
import javax.sql.DataSource;

public class SettleDemo {

    public static void main(String[] args) throws Exception {
        DataSource ds = TxnDemo.dataSource();
        TransactionService txn = new TransactionService(ds);
        SettlementService settle = new SettlementService(ds);

        LocalDate june = SettleCalendar.baseDate(2026, Month.JUNE);
        LocalDate december = SettleCalendar.baseDate(2026, Month.DECEMBER);
        System.out.printf("2026년 결산 기준일과 원가일: %s -> %s, %s -> %s%n",
                june, SettleCalendar.payDate(june), december, SettleCalendar.payDate(december));

        AccountOpenService open = new AccountOpenService(ds, RealNameCrypto.fromEnv());
        String acc = open.open(new OpenAccountRequest("김수신", "01", "9001011000001",
                null, null, null, "101", null), LocalDate.of(2026, 5, 4)).accountNo();
        System.out.println("보통예금 개설: " + acc + " (2026-05-04)");

        txn.deposit(req(acc, 1_000_000, "2026-05-04"));
        txn.deposit(req(acc, 2_000_000, "2026-05-20"));
        txn.withdraw(req(acc, 500_000, "2026-06-10"));

        System.out.println();
        System.out.println("[1] 6월 결산");
        print(settle.settle(acc, june));

        txn.deposit(req(acc, 5_000_000, "2026-07-15"));
        txn.withdraw(req(acc, 1_000_000, "2026-09-01"));
        txn.deposit(req(acc, 300_000, "2026-12-01"));

        System.out.println();
        System.out.println("[2] 12월 결산");
        print(settle.settle(acc, december));

        System.out.println();
        System.out.println("[3] 12월 결산을 한 번 더 실행");
        try {
            settle.settle(acc, december);
        } catch (DepositException e) {
            System.out.println("거절 " + e.code() + ": " + e.getMessage());
        }

        System.out.println();
        System.out.println("[4] 거래 내역");
        printHistory(ds, acc);
    }

    private static TxnRequest req(String acc, long amount, String date) {
        return new TxnRequest(acc, amount, "01", null, LocalDate.parse(date));
    }

    private static void print(SettleResult r) {
        System.out.printf("계산 기간 %s ~ %s 전날 (%d일)%n", r.from(), r.to(), r.days());
        for (SettleResult.Detail d : r.details()) {
            System.out.printf("  %s ~ %s 전날 %3d일 x %,11d원 = 적수 %,15d  연 %s%%%n",
                    d.from(), d.to(), d.days(), d.balance(), d.jeoksu(), d.rate().toPlainString());
        }
        System.out.printf("적수 합계 %,d, 평균 잔액 %,d원, 이자 %,d원, 거래번호 %s%n",
                r.jeoksu(), r.jeoksu() / r.days(), r.interest(), r.txnNo());
    }

    private static void printHistory(DataSource ds, String acc) throws Exception {
        String sql = """
                SELECT txn_seq, TO_CHAR(biz_date, 'YYYY-MM-DD'), txn_type, channel, amount, balance_after,
                       NVL(memo, ' ')
                  FROM txn_history
                 WHERE account_no = ?
                 ORDER BY txn_seq""";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, acc);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("순번 거래일       구분 채널        금액     거래후잔액 적요");
                while (rs.next()) {
                    System.out.printf("%4d %s %4s %4s %,11d %,13d %s%n", rs.getInt(1), rs.getString(2),
                            rs.getString(3), rs.getString(4), rs.getLong(5), rs.getLong(6), rs.getString(7));
                }
            }
        }
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(
                "SELECT TO_CHAR(last_txn_date, 'YYYY-MM-DD'), balance FROM account WHERE account_no = ?")) {
            ps.setString(1, acc);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                System.out.printf("계좌 최종 거래일 %s, 잔액 %,d원%n", rs.getString(1), rs.getLong(2));
            }
        }
    }
}
