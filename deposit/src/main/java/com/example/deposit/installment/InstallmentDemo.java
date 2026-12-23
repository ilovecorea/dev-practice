package com.example.deposit.installment;

import com.example.deposit.account.AccountOpenService;
import com.example.deposit.account.DepositException;
import com.example.deposit.account.OpenAccountRequest;
import com.example.deposit.account.RealNameCrypto;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import javax.sql.DataSource;
import oracle.ucp.jdbc.PoolDataSource;
import oracle.ucp.jdbc.PoolDataSourceFactory;

public class InstallmentDemo {

    private static final LocalDate OPEN = LocalDate.parse("2026-01-10");
    private static final long MONTHLY = 100_000;
    private static AccountOpenService open;
    private static InstallmentService service;

    public static void main(String[] args) throws Exception {
        DataSource ds = pooledDataSource();
        open = new AccountOpenService(ds, RealNameCrypto.fromEnv());
        service = new InstallmentService(ds);

        String a1 = run("[1] 12회 모두 약정일에 입금, 만기일에 해지", 12, Map.of(), "2027-01-10", true);
        run("[2] 3회차를 10일 늦게 입금, 만기일에 해지", 12, Map.of(3, "2026-03-20"), "2027-01-10", true);
        run("[3] 2회차를 1회차와 같은 날 미리 입금, 만기일에 해지", 12, Map.of(2, "2026-01-10"), "2027-01-10", true);
        run("[4] 6회 입금 후 중도해지", 6, Map.of(), "2026-07-10", false);
        run("[5] 11회만 입금, 만기일에 해지", 11, Map.of(), "2027-01-10", false);
        run("[6] 12회 모두 입금, 만기 30일 뒤 해지", 12, Map.of(), "2027-02-09", false);

        System.out.println();
        System.out.println("[7] 거절되는 요청");
        String a7 = openAccount();
        service.start(a7, MONTHLY, "01", OPEN);
        for (int round = 2; round <= 12; round++) {
            service.pay(a7, "01", OPEN.plusMonths(round - 1));
        }
        tryRun("13회차 입금", () -> service.pay(a7, "01", LocalDate.parse("2026-12-20")));
        tryRun("만기일에 입금", () -> service.pay(a7, "01", LocalDate.parse("2027-01-10")));
        tryRun("해지한 계좌에 입금", () -> service.pay(a1, "01", LocalDate.parse("2026-12-20")));
        tryRun("보통예금 계좌에 입금", () -> service.pay("10100000016", "01", LocalDate.parse("2026-12-20")));
        String a24 = open.open(new OpenAccountRequest("김수신", "01", "9001011000001",
                null, null, null, "301", 24), OPEN).accountNo();
        tryRun("이율을 등록하지 않은 24개월 적금 시작", () -> service.start(a24, MONTHLY, "01", OPEN));
    }

    /** 연결을 재사용하는 커넥션 풀. 거래마다 새로 접속하면 ORA-12516이 발생할 수 있다. */
    private static DataSource pooledDataSource() throws Exception {
        PoolDataSource pool = PoolDataSourceFactory.getPoolDataSource();
        pool.setConnectionFactoryClassName("oracle.jdbc.pool.OracleDataSource");
        pool.setURL(System.getenv().getOrDefault("DB_URL", "jdbc:oracle:thin:@//localhost:1521/ORCLPDB1"));
        pool.setUser(System.getenv().getOrDefault("DB_USER", "deposit"));
        pool.setPassword(System.getenv().getOrDefault("DB_PASSWORD", "deposit123"));
        pool.setInitialPoolSize(2);
        pool.setMaxPoolSize(5);
        return pool;
    }

    private static String run(String title, int rounds, Map<Integer, String> paidOn, String payDate,
                              boolean showLines) {
        String acc = openAccount();
        BigDecimal rate = service.start(acc, MONTHLY, "01", OPEN);
        for (int round = 2; round <= rounds; round++) {
            LocalDate d = paidOn.containsKey(round) ? LocalDate.parse(paidOn.get(round)) : OPEN.plusMonths(round - 1);
            service.pay(acc, "01", d);
        }
        InstallmentCloseResult c = service.close(acc, "01", LocalDate.parse(payDate));
        System.out.println();
        System.out.printf("%s: %s, 월 100,000원, 약정이율 연 %s%%, 만기일 %s%n",
                title, acc, rate.toPlainString(), OPEN.plusMonths(12));
        if (showLines) {
            for (InstallmentCloseResult.Line l : c.lines()) {
                System.out.printf("  %2d회차 %s ~ %s 전날 %3d일 -> %s원%n", l.roundNo(), l.from(), l.to(), l.days(),
                        l.exact().toPlainString());
            }
        }
        if (c.contractInterest() > 0) {
            System.out.printf("  계약금액 이자 %,d원, 실제 입금일 기준 이자 %,d원%n", c.contractInterest(), c.actualInterest());
        } else {
            System.out.printf("  저축금 %d건, 중도해지이율 연 %s%% 이자 %,d원%n", c.lines().size(),
                    c.lines().get(0).rate().toPlainString(), c.actualInterest());
        }
        if (c.afterInterest() > 0) {
            System.out.printf("  만기후 이자 %,d원%n", c.afterInterest());
        }
        System.out.printf("  %s 원금 %,d원, 이자 %,d원, 지급액 %,d원%n", c.closeType(), c.principal(), c.interest(),
                c.payAmount());
        return acc;
    }

    private static String openAccount() {
        return open.open(new OpenAccountRequest("김수신", "01", "9001011000001",
                null, null, null, "301", 12), OPEN).accountNo();
    }

    private static void tryRun(String title, Runnable r) {
        try {
            r.run();
            System.out.println(title + ": 처리됨");
        } catch (DepositException e) {
            System.out.println(title + ": 거절 " + e.code() + " " + e.getMessage());
        } catch (IllegalStateException e) {
            Throwable cause = e.getCause() == null ? e : e.getCause();
            System.out.println(title + ": 오류 " + cause.getMessage());
        }
    }
}
