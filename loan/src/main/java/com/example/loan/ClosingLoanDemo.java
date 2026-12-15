package com.example.loan;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.time.LocalDate;

/** 7편 마감 실습용 대출 두 건을 실행한다. 상환 계좌는 여신 앱 API로 등록한다. */
public class ClosingLoanDemo {

    public static void main(String[] args) throws Exception {
        String url = System.getenv().getOrDefault("DB_URL", "jdbc:oracle:thin:@//localhost:1561/FREEPDB1");
        String user = System.getenv().getOrDefault("DB_USER", "loan");
        String password = System.getenv().getOrDefault("DB_PASSWORD", "loan123");

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            var service = new LoanOpenService(conn);
            LocalDate loanDate = LocalDate.of(2027, 1, 25);
            BigDecimal rate = new BigDecimal("0.06");
            String a = service.open("C000000001", RepayMethod.BULLET, 3_000_000, rate, 3, loanDate, null);
            System.out.printf("%s C000000001 %s 3,000,000원 실행%n", a, RepayMethod.BULLET.label());
            String b = service.open("C000000003", RepayMethod.EQUAL_PAYMENT, 2_400_000, rate, 12, loanDate, null);
            System.out.printf("%s C000000003 %s 2,400,000원 실행%n", b, RepayMethod.EQUAL_PAYMENT.label());
        }
    }
}
