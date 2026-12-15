package com.example.deposit.txn;

import com.example.deposit.account.AccountOpenService;
import com.example.deposit.account.DepositException;
import com.example.deposit.account.OpenAccountRequest;
import com.example.deposit.account.RealNameCrypto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.concurrent.CyclicBarrier;
import javax.sql.DataSource;

/** 같은 계좌에 출금 두 건이 동시에 들어올 때, 잠금이 있는 코드와 없는 코드의 결과를 비교한다. */
public class RaceDemo {

    public static void main(String[] args) throws Exception {
        DataSource ds = TxnDemo.dataSource();
        TransactionService service = new TransactionService(ds);
        AccountOpenService openService = new AccountOpenService(ds, RealNameCrypto.fromEnv());
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));

        String unsafeAccount = openSavings(openService, today);
        String safeAccount = openSavings(openService, today);
        service.deposit(new TxnRequest(unsafeAccount, 70_000, "01", "현금입금", today));
        service.deposit(new TxnRequest(safeAccount, 70_000, "01", "현금입금", today));

        System.out.println("[잠금 없는 출금] 계좌 " + unsafeAccount + ", 잔액 70,000원에서 50,000원씩 동시에 두 번");
        CyclicBarrier barrier = new CyclicBarrier(2);
        runTwice(name -> unsafeWithdraw(ds, unsafeAccount, 50_000, barrier, name));
        System.out.printf("최종 잔액 %,d원%n%n", balance(ds, unsafeAccount));

        System.out.println("[FOR UPDATE 출금] 계좌 " + safeAccount + ", 잔액 70,000원에서 50,000원씩 동시에 두 번");
        CyclicBarrier start = new CyclicBarrier(2);
        runTwice(name -> {
            start.await();
            try {
                TxnResult r = service.withdraw(new TxnRequest(safeAccount, 50_000, "02", "ATM출금", today));
                System.out.printf("%s: 출금 성공, 잔액 %,d원%n", name, r.balanceAfter());
            } catch (DepositException e) {
                System.out.printf("%s: 거절 [%s] %s%n", name, e.code(), e.getMessage());
            }
        });
        System.out.printf("최종 잔액 %,d원%n", balance(ds, safeAccount));
    }

    interface Job {
        void run(String name) throws Exception;
    }

    private static void runTwice(Job job) throws InterruptedException {
        Thread a = Thread.ofPlatform().start(() -> call(job, "출금A"));
        Thread b = Thread.ofPlatform().start(() -> call(job, "출금B"));
        a.join();
        b.join();
    }

    private static void call(Job job, String name) {
        try {
            job.run(name);
        } catch (Exception e) {
            System.out.println(name + ": " + e);
        }
    }

    private static String openSavings(AccountOpenService service, LocalDate today) {
        return service.open(new OpenAccountRequest(
                "김수신", "01", "9001011000001", null, null, null, "101", null), today).accountNo();
    }

    /** 잘못된 예. 잔액을 잠그지 않고 읽은 뒤, 계산한 잔액으로 덮어쓴다. */
    private static void unsafeWithdraw(DataSource ds, String accountNo, long amount, CyclicBarrier barrier,
                                       String name) throws Exception {
        try (Connection conn = ds.getConnection()) {
            conn.setAutoCommit(false);
            long before = balance(conn, accountNo);
            barrier.await(); // 두 출금이 모두 잔액을 읽은 뒤에 진행한다
            if (before < amount) {
                System.out.println(name + ": 잔액 부족");
                conn.rollback();
                return;
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE account SET balance = ? WHERE account_no = ?")) {
                ps.setLong(1, before - amount);
                ps.setString(2, accountNo);
                ps.executeUpdate();
            }
            conn.commit();
            System.out.printf("%s: 읽은 잔액 %,d원, 출금 성공, 저장한 잔액 %,d원%n", name, before, before - amount);
        }
    }

    private static long balance(DataSource ds, String accountNo) throws Exception {
        try (Connection conn = ds.getConnection()) {
            return balance(conn, accountNo);
        }
    }

    private static long balance(Connection conn, String accountNo) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement("SELECT balance FROM account WHERE account_no = ?")) {
            ps.setString(1, accountNo);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }
}
