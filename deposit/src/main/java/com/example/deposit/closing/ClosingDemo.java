package com.example.deposit.closing;

import com.example.deposit.account.AccountOpenService;
import com.example.deposit.account.DepositException;
import com.example.deposit.account.OpenAccountRequest;
import com.example.deposit.account.RealNameCrypto;
import com.example.deposit.settle.SettlementService;
import com.example.deposit.tax.WithholdingService;
import com.example.deposit.txn.TransactionService;
import com.example.deposit.txn.TxnRequest;
import java.time.LocalDate;
import javax.sql.DataSource;
import oracle.ucp.jdbc.PoolDataSource;
import oracle.ucp.jdbc.PoolDataSourceFactory;

public class ClosingDemo {

    public static void main(String[] args) throws Exception {
        DataSource ds = pooledDataSource();
        BusinessCalendar calendar = new BusinessCalendar(ds);

        System.out.println("[1] 영업일 달력");
        for (String d : new String[] {"2026-12-24", "2026-12-25", "2026-12-26", "2026-12-28"}) {
            LocalDate date = LocalDate.parse(d);
            System.out.printf("  %s %s 영업일 %s%n", date, date.getDayOfWeek(), calendar.isBusinessDay(date));
        }
        System.out.println("  2026-12-24 다음 영업일: " + calendar.nextBusinessDay(LocalDate.parse("2026-12-24")));
        System.out.println("  2026-12-31 다음 영업일: " + calendar.nextBusinessDay(LocalDate.parse("2026-12-31")));

        System.out.println();
        System.out.println("[2] 2026년 12월 보통예금 결산 배치");
        SettleBatch batch = new SettleBatch(ds, new SettlementService(ds, new WithholdingService()), calendar);
        LocalDate base = LocalDate.parse("2026-12-20");
        printBatch("첫 실행", batch.run(base));
        printBatch("다시 실행", batch.run(base));

        System.out.println();
        System.out.println("[3] 일마감");
        DailyCloseService closing = new DailyCloseService(ds);
        TransactionService txn = new TransactionService(ds);
        String a = new AccountOpenService(ds, RealNameCrypto.fromEnv())
                .open(new OpenAccountRequest("김수신", "01", "9001011000001", null, null, null, "101", null),
                        LocalDate.parse("2026-12-21"))
                .accountNo();
        txn.deposit(new TxnRequest(a, 500_000, "01", "현금입금", LocalDate.parse("2026-12-21")));
        txn.withdraw(new TxnRequest(a, 120_000, "01", "현금출금", LocalDate.parse("2026-12-22")));
        LocalDate d21 = LocalDate.parse("2026-12-21");
        tryClose(closing, "2026-12-21");
        for (DailyCloseService.Mismatch m : closing.mismatches(d21)) {
            System.out.printf("  잔액 불일치: %s 순번 %d 거래 %s, 예상 %,d원, 기록 %,d원%n", m.accountNo(), m.txnSeq(),
                    m.txnType(), m.expected(), m.actual());
            // 실습에서는 담당자가 원인을 확인했다고 보고 예외로 등록한다.
            closing.addException(d21, m.accountNo(), "실습 데이터 확인: 앞 편 실습에서 생긴 불일치");
        }
        tryClose(closing, "2026-12-21");
        tryRun("12-21 입금", () -> txn.deposit(new TxnRequest(a, 10_000, "01", "현금입금", d21)));
        tryClose(closing, "2026-12-21");
        tryClose(closing, "2026-12-23");
        tryClose(closing, "2026-12-22");
        tryClose(closing, "2026-12-25");
    }

    private static void printBatch(String title, SettleBatch.Result r) {
        System.out.printf("  %s: 기준일 %s, 원가일 %s, 대상 %d, 결산 %d, 결산이자 %,d원, 건너뜀 %s, 실패 %s%n", title,
                r.baseDate(), r.payDate(), r.targets(), r.settled(), r.interest(), r.skipped(), r.failed());
    }

    private static void tryClose(DailyCloseService closing, String date) {
        try {
            DailyCloseService.Result r = closing.close(LocalDate.parse(date));
            System.out.printf("  %s 마감: 거래 %d건, 증가 %,d원, 감소 %,d원, 예외 계좌 %d%n", date,
                    r.txnCount(), r.credit(), r.debit(), r.exceptions());
        } catch (DepositException e) {
            System.out.println("  " + date + " 마감: 거절 " + e.code() + " " + e.getMessage());
        }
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
