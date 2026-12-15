package com.example.loan;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.time.LocalDate;

/** 상환 방식이 다른 대출 세 건을 원장과 스케줄에 저장한다. */
public class LoanOpenDemo {

    public static void main(String[] args) throws Exception {
        String url = System.getenv().getOrDefault("DB_URL", "jdbc:oracle:thin:@//localhost:1561/FREEPDB1");
        String user = System.getenv().getOrDefault("DB_USER", "loan");
        String password = System.getenv().getOrDefault("DB_PASSWORD", "loan123");

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            var service = new LoanOpenService(conn);
            LocalDate loanDate = LocalDate.of(2026, 1, 31);
            BigDecimal rate = new BigDecimal("0.06");
            for (RepayMethod method : RepayMethod.values()) {
                String loanNo = service.open("C000000001", method, 12_000_000, rate, 12, loanDate, null);
                System.out.printf("%s %s 실행%n", loanNo, method.label());
            }
        }
    }
}
