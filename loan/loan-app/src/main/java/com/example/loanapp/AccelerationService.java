package com.example.loanapp;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 연체한 대출의 기한의 이익 상실. 은행여신거래기본약관(가계용) 제7조 제2항과 제5항을 실습 규칙으로 옮겼다.
 * 분할상환 대출은 2회 이상 연속 지체, 만기일시상환 대출은 이자를 1개월 지체하면 사유가 생긴다.
 */
@Service
public class AccelerationService {

    /** 대출 원금이 이 금액 미만이면 상실 예정일 10영업일 전까지, 이상이면 7영업일 전까지 통지한다. */
    static final long TEN_DAY_NOTICE_LIMIT = 30_000_000;

    public record Notice(String loanNo, List<Integer> overdueSeqs, LocalDate sentDate, LocalDate accelDate) {
    }

    public record Accelerated(String loanNo, String status, LocalDate accelDate, long balance) {
    }

    record Loan(String loanNo, String repayMethod, long loanAmount, long balance, String status) {
    }

    record Overdue(int seq, LocalDate dueDate) {
    }

    private final JdbcClient jdbc;

    public AccelerationService(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** 기한의 이익 상실 사유를 확인하고, 상실 예정일을 정해 채무자에게 통지한다. */
    @Transactional
    public Notice notice(String loanNo, LocalDate sentDate) {
        Loan loan = loan(loanNo);
        if (!loan.status().equals("ACTIVE")) {
            throw new IllegalArgumentException("정상 대출이 아님: " + loanNo + " " + loan.status());
        }
        List<Overdue> overdue = overdue(loanNo, sentDate);
        if (!hasCause(loan, overdue, sentDate)) {
            throw new IllegalArgumentException("기한의 이익 상실 사유 없음: 지체 회차 " + seqs(overdue));
        }
        int days = loan.loanAmount() < TEN_DAY_NOTICE_LIMIT ? 10 : 7;
        LocalDate accelDate = BusinessDays.plus(sentDate, days);
        String content = "지체 회차 " + seqs(overdue) + ", " + accelDate + "에 기한의 이익 상실 예정, "
                + "상실 후 대출 잔액 전부를 곧 갚아야 함(통지 " + days + "영업일 전)";
        jdbc.sql("""
                        INSERT INTO loan_notice (notice_id, loan_no, notice_type, sent_date, effective_date, content)
                        VALUES (notice_seq.NEXTVAL, ?, 'ACCEL', ?, ?, ?)""")
                .params(loanNo, Date.valueOf(sentDate), Date.valueOf(accelDate), content).update();
        return new Notice(loanNo, seqs(overdue), sentDate, accelDate);
    }

    /** 상실 예정일이 지났고 그때까지 연체가 풀리지 않았으면 기한의 이익을 상실시킨다. */
    @Transactional
    public Accelerated accelerate(String loanNo, LocalDate baseDate) {
        Loan loan = loan(loanNo);
        LocalDate accelDate = jdbc.sql("""
                        SELECT MAX(effective_date) FROM loan_notice WHERE loan_no = ? AND notice_type = 'ACCEL'""")
                .param(loanNo).query(LocalDate.class).optional()
                .orElseThrow(() -> new IllegalArgumentException("기한의 이익 상실 통지 없음: " + loanNo));
        if (baseDate.isBefore(accelDate)) {
            throw new IllegalArgumentException("상실 예정일 전: 예정일 " + accelDate);
        }
        if (!hasCause(loan, overdue(loanNo, baseDate), baseDate)) {
            throw new IllegalArgumentException("연체가 해소되어 기한의 이익을 상실시키지 않음: " + loanNo);
        }
        jdbc.sql("UPDATE loan_account SET status = 'ACCELERATED', accel_date = ? WHERE loan_no = ?")
                .params(Date.valueOf(accelDate), loanNo).update();
        return new Accelerated(loanNo, "ACCELERATED", accelDate, loan.balance());
    }

    private boolean hasCause(Loan loan, List<Overdue> overdue, LocalDate baseDate) {
        if (overdue.isEmpty()) {
            return false;
        }
        if (loan.repayMethod().equals("BULLET")) {
            // 이자를 지급해야 할 때부터 1개월간 지체했는가
            return !overdue.getFirst().dueDate().plusMonths(1).isAfter(baseDate);
        }
        // 분할상환원리금을 2회 이상 연속 지체했는가. 미납 회차는 가장 오래된 회차부터 이어진다.
        return overdue.size() >= 2;
    }

    /** 기준일 전에 약정 상환일이 지났는데 다 갚지 않은 회차. */
    private List<Overdue> overdue(String loanNo, LocalDate baseDate) {
        return jdbc.sql("""
                        SELECT seq, due_date FROM loan_schedule
                         WHERE loan_no = ? AND due_date < ? AND status IN ('DUE', 'PARTIAL') ORDER BY seq""")
                .params(loanNo, Date.valueOf(baseDate)).query(Overdue.class).list();
    }

    private Loan loan(String loanNo) {
        return jdbc.sql("SELECT loan_no, repay_method, loan_amount, balance, status FROM loan_account WHERE loan_no = ?")
                .param(loanNo).query(Loan.class).optional()
                .orElseThrow(() -> new IllegalArgumentException("대출 없음: " + loanNo));
    }

    private static List<Integer> seqs(List<Overdue> overdue) {
        return overdue.stream().map(Overdue::seq).toList();
    }
}
