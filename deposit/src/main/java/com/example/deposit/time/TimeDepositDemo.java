package com.example.deposit.time;

import com.example.deposit.account.AccountOpenService;
import com.example.deposit.account.DepositException;
import com.example.deposit.account.OpenAccountRequest;
import com.example.deposit.account.OpenAccountResult;
import com.example.deposit.account.RealNameCrypto;
import com.example.deposit.txn.TxnDemo;
import java.time.LocalDate;
import javax.sql.DataSource;

public class TimeDepositDemo {

    private static AccountOpenService open;
    private static TimeDepositService service;

    public static void main(String[] args) throws Exception {
        DataSource ds = TxnDemo.dataSource();
        open = new AccountOpenService(ds, RealNameCrypto.fromEnv());
        service = new TimeDepositService(ds);

        String a1 = run("[1] 만기일에 해지", "2026-03-15", "2027-03-15");
        run("[2] 6개월 만에 중도해지", "2026-03-15", "2026-09-15");
        run("[3] 만기 30일 뒤 해지", "2026-03-15", "2027-04-14");
        run("[4] 이율을 바꾼 날 가입, 만기 해지", "2026-07-01", "2027-07-01");
        run("[5] 윤년이 낀 1년, 만기 해지", "2027-06-01", "2028-06-01");

        System.out.println();
        System.out.println("[6] 거절되는 요청");
        OpenAccountResult r = openAccount("2026-03-15");
        service.deposit(r.accountNo(), 10_000_000, "01", LocalDate.parse("2026-03-15"));
        tryRun("같은 계좌에 원금을 한 번 더 입금",
                () -> service.deposit(r.accountNo(), 1_000_000, "01", LocalDate.parse("2026-03-15")));
        tryRun("해지한 계좌를 다시 해지", () -> service.close(a1, "01", LocalDate.parse("2027-03-16")));
        tryRun("보통예금 계좌를 해지", () -> service.close("10100000016", "01", LocalDate.parse("2027-03-16")));
    }

    private static String run(String title, String openDate, String payDate) {
        OpenAccountResult r = openAccount(openDate);
        java.math.BigDecimal rate = service.deposit(r.accountNo(), 10_000_000, "01", LocalDate.parse(openDate));
        CloseResult c = service.close(r.accountNo(), "01", LocalDate.parse(payDate));
        System.out.println();
        System.out.printf("%s: %s, 원금 10,000,000원, 약정이율 연 %s%%, 만기일 %s%n",
                title, r.accountNo(), rate.toPlainString(), r.maturityDate());
        for (CloseResult.Line l : c.lines()) {
            System.out.printf("  %-7s %s ~ %s 전날 %3d일 연 %s%% -> %s원%n", l.rateName(), l.from(), l.to(),
                    l.days(), l.rate().toPlainString(), l.exact().toPlainString());
        }
        System.out.printf("  %s 이자 %,d원, 지급액 %,d원%n", c.closeType(), c.interest(), c.payAmount());
        return r.accountNo();
    }

    private static OpenAccountResult openAccount(String date) {
        return open.open(new OpenAccountRequest("김수신", "01", "9001011000001",
                null, null, null, "201", 12), LocalDate.parse(date));
    }

    private static void tryRun(String title, Runnable r) {
        try {
            r.run();
            System.out.println(title + ": 처리됨");
        } catch (DepositException e) {
            System.out.println(title + ": 거절 " + e.code() + " " + e.getMessage());
        }
    }
}
