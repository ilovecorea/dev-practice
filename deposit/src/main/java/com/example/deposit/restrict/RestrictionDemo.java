package com.example.deposit.restrict;

import com.example.deposit.account.AccountOpenService;
import com.example.deposit.account.DepositException;
import com.example.deposit.account.OpenAccountRequest;
import com.example.deposit.account.RealNameCrypto;
import com.example.deposit.tax.WithholdingService;
import com.example.deposit.time.CloseResult;
import com.example.deposit.time.TimeDepositService;
import com.example.deposit.txn.TransactionService;
import com.example.deposit.txn.TxnRequest;
import java.time.LocalDate;
import javax.sql.DataSource;
import oracle.ucp.jdbc.PoolDataSource;
import oracle.ucp.jdbc.PoolDataSourceFactory;

public class RestrictionDemo {

    private static final LocalDate DAY = LocalDate.parse("2026-12-15");

    public static void main(String[] args) throws Exception {
        DataSource ds = pooledDataSource();
        AccountOpenService open = new AccountOpenService(ds, RealNameCrypto.fromEnv());
        TransactionService txn = new TransactionService(ds);
        RestrictionService restrict = new RestrictionService(ds);

        System.out.println("[1] 보통예금 1,000,000원에 법원 압류 300,000원");
        String a = openDemand(open);
        txn.deposit(new TxnRequest(a, 1_000_000, "01", "현금입금", DAY));
        long seizure = restrict.register(a, "03", 300_000L, "압류명령 2026타채1001", DAY);
        printPayable(restrict, a);
        tryRun("800,000원 출금", () -> txn.withdraw(new TxnRequest(a, 800_000, "01", "현금출금", DAY)));
        tryRun("700,000원 출금", () -> txn.withdraw(new TxnRequest(a, 700_000, "01", "현금출금", DAY)));
        printPayable(restrict, a);

        System.out.println();
        System.out.println("[2] 같은 계좌에 통장 사고신고");
        txn.deposit(new TxnRequest(a, 200_000, "01", "현금입금", DAY));
        long lost = restrict.register(a, "01", null, "사고신고서 20261215-01", DAY);
        printPayable(restrict, a);
        tryRun("10,000원 출금", () -> txn.withdraw(new TxnRequest(a, 10_000, "01", "현금출금", DAY)));
        tryRun("근거 문서 없이 사고신고 해제", () -> restrict.release(lost, "", DAY));
        tryRun("사고신고 해제", () -> restrict.release(lost, "본인확인 20261215-01", DAY));
        tryRun("같은 사고신고 다시 해제", () -> restrict.release(lost, "본인확인 20261215-02", DAY));
        printPayable(restrict, a);

        System.out.println();
        System.out.println("[3] 법원 압류 해제 뒤 출금");
        tryRun("압류 해제", () -> restrict.release(seizure, "해제통지서 2026타채1001", DAY));
        tryRun("500,000원 출금", () -> txn.withdraw(new TxnRequest(a, 500_000, "01", "현금출금", DAY)));
        printPayable(restrict, a);

        System.out.println();
        System.out.println("[4] 전기통신금융사기 지급정지 계좌");
        String b = openDemand(open);
        txn.deposit(new TxnRequest(b, 3_000_000, "01", "이체입금", DAY));
        restrict.register(b, "02", null, "피해구제신청 20261215-07", DAY);
        printPayable(restrict, b);
        tryRun("100,000원 출금", () -> txn.withdraw(new TxnRequest(b, 100_000, "01", "현금출금", DAY)));
        tryRun("국세 압류 등록", () -> restrict.register(b, "04", 1_000_000L, "압류통지서 세무-1207", DAY));

        System.out.println();
        System.out.println("[5] 정기예금 질권");
        TimeDepositService time = new TimeDepositService(ds, new WithholdingService());
        String c = open.open(new OpenAccountRequest("김수신", "01", "9001011000001", null, null, null, "201", 12),
                DAY).accountNo();
        time.deposit(c, 5_000_000, "01", DAY);
        long pledge = restrict.register(c, "05", 5_000_000L, "질권설정승낙서 20261215-03", DAY);
        tryRun("질권 중 해지", () -> time.close(c, "01", LocalDate.parse("2027-03-15")));
        tryRun("보통예금에 질권 등록", () -> restrict.register(a, "05", 100_000L, "질권설정승낙서 20261215-04", DAY));
        restrict.release(pledge, "대출상환확인서 20270315-01", LocalDate.parse("2027-03-15"));
        CloseResult r = time.close(c, "01", LocalDate.parse("2027-03-15"));
        System.out.printf("  질권 해제 뒤 해지: %s, 이자 %,d원, 지급액 %,d원%n", r.closeType(), r.interest(),
                r.payAmount());
    }

    private static String openDemand(AccountOpenService open) {
        return open.open(new OpenAccountRequest("김수신", "01", "9001011000001", null, null, null, "101", null), DAY)
                .accountNo();
    }

    private static void printPayable(RestrictionService restrict, String accountNo) {
        long[] v = restrict.balanceAndPayable(accountNo);
        System.out.printf("  %s 잔액 %,d원, 지급 가능 %,d원%n", accountNo, v[0], v[1]);
    }

    private static void tryRun(String label, Runnable work) {
        try {
            work.run();
            System.out.println("  " + label + ": 처리됨");
        } catch (DepositException e) {
            System.out.println("  " + label + ": 거절 " + e.code() + " " + e.getMessage());
        }
    }

    /** 연결을 재사용하는 커넥션 풀. 8편의 InstallmentDemo 와 같다. */
    private static DataSource pooledDataSource() throws Exception {
        PoolDataSource pool = PoolDataSourceFactory.getPoolDataSource();
        pool.setConnectionFactoryClassName("oracle.jdbc.pool.OracleDataSource");
        pool.setURL(System.getenv().getOrDefault("DB_URL", "jdbc:oracle:thin:@//localhost:1521/FREEPDB1"));
        pool.setUser(System.getenv().getOrDefault("DB_USER", "deposit"));
        pool.setPassword(System.getenv().getOrDefault("DB_PASSWORD", "deposit123"));
        pool.setInitialPoolSize(2);
        pool.setMaxPoolSize(5);
        return pool;
    }
}
