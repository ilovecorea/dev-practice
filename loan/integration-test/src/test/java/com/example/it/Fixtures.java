package com.example.it;

import static com.example.it.LoanSystems.CUSTOMER;
import static com.example.it.LoanSystems.DEPOSIT;
import static com.example.it.LoanSystems.LOAN;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map;

import com.example.loan.LoanOpenService;
import com.example.loan.RepayMethod;

/** 시나리오마다 고객, 계좌, 대출을 새로 만든다. 테스트끼리 데이터를 함께 쓰지 않게 고객 번호를 테스트마다 다르게 준다. */
final class Fixtures {

    private Fixtures() {
    }

    /** 고객 원장 적재 테이블에 한 행을 넣고 원장에 옮긴다. 실명번호는 실습용 가짜 값이다. */
    static void customer(String customerNo, String name, String realNameNo) {
        LoanSystems.db("cust", "cust123").sql("""
                        INSERT INTO customer_load VALUES ('DEPOSIT', ?, ?, DATE '1980-01-01', ?, '010-0000-0000',
                                                          '서울시 중구 세종대로 1', DATE '2026-01-01')""")
                .params(customerNo, name, realNameNo).update();
        LoanSystems.post(CUSTOMER + "/customers/load", null);
    }

    static String account(String customerNo, String productType, long amount) {
        return LoanSystems.post(DEPOSIT + "/accounts",
                Map.of("customerNo", customerNo, "productType", productType, "amount", amount))
                .body().get("accountNo").asString();
    }

    static long balance(String accountNo) {
        return LoanSystems.get(DEPOSIT + "/accounts/" + accountNo).body().get("balance").asLong();
    }

    /** 1편의 대출 실행 코드(LoanOpenService)로 대출 원장과 상환 스케줄을 만든다. */
    static String loan(String customerNo, RepayMethod method, long amount, int months, LocalDate loanDate) {
        try (Connection conn = LoanSystems.connect("loan", "loan123")) {
            return new LoanOpenService(conn).open(customerNo, method, amount, new BigDecimal("0.06"), months,
                    loanDate, null);
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    static LoanSystems.Response registerRepayAccount(String loanNo, String accountNo) {
        return LoanSystems.put(LOAN + "/loans/" + loanNo + "/repay-account", Map.of("accountNo", accountNo));
    }

    static LoanSystems.Response autoTransfer(LocalDate date, String loanNo) {
        return LoanSystems.post(LOAN + "/auto-transfers?date=" + date + "&loanNo=" + loanNo, null);
    }

    /** 회차의 상환일과 원리금. */
    static Map<String, Object> installment(String loanNo, int seq) {
        return LoanSystems.db("loan", "loan123").sql("""
                        SELECT due_date, payment, status FROM loan_schedule WHERE loan_no = ? AND seq = ?""")
                .params(loanNo, seq).query().singleRow();
    }

    static LocalDate dueDate(String loanNo, int seq) {
        return ((java.sql.Timestamp) installment(loanNo, seq).get("DUE_DATE")).toLocalDateTime().toLocalDate();
    }

    static long payment(String loanNo, int seq) {
        return ((Number) installment(loanNo, seq).get("PAYMENT")).longValue();
    }
}
