package com.example.loan;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/** 대출 원장 한 건과 상환 스케줄을 한 트랜잭션으로 저장한다. */
public class LoanOpenService {

    private static final String NEXT_LOAN_NO =
            "SELECT 'L' || TO_CHAR(SYSDATE, 'YYYYMMDD') || LPAD(loan_no_seq.NEXTVAL, 5, '0') FROM DUAL";
    private static final String INSERT_LOAN = """
            INSERT INTO loan_account (loan_no, customer_no, repay_method, loan_amount, balance,
                                      annual_rate, term_months, loan_date, maturity_date, repay_account_no)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""";
    private static final String INSERT_SCHEDULE = """
            INSERT INTO loan_schedule (loan_no, seq, due_date, principal, interest, payment, balance_after)
            VALUES (?, ?, ?, ?, ?, ?, ?)""";

    private final Connection conn;

    public LoanOpenService(Connection conn) {
        this.conn = conn;
    }

    public String open(String customerNo, RepayMethod method, long amount, BigDecimal annualRate,
                       int months, LocalDate loanDate, String repayAccountNo) throws SQLException {
        List<Installment> schedule = ScheduleCalculator.calculate(method, amount, annualRate, months, loanDate);
        conn.setAutoCommit(false);
        try {
            String loanNo = nextLoanNo();
            try (PreparedStatement ps = conn.prepareStatement(INSERT_LOAN)) {
                ps.setString(1, loanNo);
                ps.setString(2, customerNo);
                ps.setString(3, method.name());
                ps.setLong(4, amount);
                ps.setLong(5, amount);
                ps.setBigDecimal(6, annualRate);
                ps.setInt(7, months);
                ps.setDate(8, Date.valueOf(loanDate));
                ps.setDate(9, Date.valueOf(schedule.getLast().dueDate()));
                ps.setString(10, repayAccountNo);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(INSERT_SCHEDULE)) {
                for (Installment i : schedule) {
                    ps.setString(1, loanNo);
                    ps.setInt(2, i.seq());
                    ps.setDate(3, Date.valueOf(i.dueDate()));
                    ps.setLong(4, i.principal());
                    ps.setLong(5, i.interest());
                    ps.setLong(6, i.payment());
                    ps.setLong(7, i.balanceAfter());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            conn.commit();
            return loanNo;
        } catch (SQLException | RuntimeException e) {
            conn.rollback();
            throw e;
        }
    }

    private String nextLoanNo() throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(NEXT_LOAN_NO);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getString(1);
        }
    }
}
