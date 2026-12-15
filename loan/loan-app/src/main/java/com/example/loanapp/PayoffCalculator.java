package com.example.loanapp;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * 기준일에 갚아야 할 금액과 지연배상금을 계산한다.
 * 지연배상금은 약정 상환일이 지난 회차의 미납 원리금에, 약정 이율에 연 3%p를 더한 율로,
 * 1년을 365일(윤년은 366일)로 보고 1일 단위로 계산한다(가산 폭 3%p는 실습에서 정한 값).
 */
@Component
public class PayoffCalculator {

    static final BigDecimal LATE_SPREAD = new BigDecimal("0.03");
    /** 대출 원금이 이 금액 미만이면 기한의 이익을 상실해도 약정 상환일이 오지 않은 원금에는 지연배상금을 받지 않는다. */
    static final long LATE_CHARGE_LIMIT_AMOUNT = 50_000_000;

    record Loan(String loanNo, String status, long loanAmount, BigDecimal annualRate, LocalDate loanDate,
                LocalDate accelDate) {
    }

    record Row(int seq, LocalDate dueDate, long principalDue, long interestDue) {
    }

    private final JdbcClient jdbc;

    public PayoffCalculator(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Payoff calculate(String loanNo, LocalDate baseDate) {
        Loan loan = jdbc.sql("""
                        SELECT loan_no, status, loan_amount, annual_rate, loan_date, accel_date
                          FROM loan_account WHERE loan_no = ?""")
                .param(loanNo).query(Loan.class).optional()
                .orElseThrow(() -> new IllegalArgumentException("대출 없음: " + loanNo));
        List<Row> rows = jdbc.sql("""
                        SELECT seq, due_date, principal - paid_principal AS principal_due,
                               interest - paid_interest AS interest_due
                          FROM loan_schedule WHERE loan_no = ? AND status IN ('DUE', 'PARTIAL') ORDER BY seq""")
                .param(loanNo).query(Row.class).list();
        BigDecimal lateRate = loan.annualRate().add(LATE_SPREAD);
        boolean accelerated = loan.status().equals("ACCELERATED");

        List<Payoff.Line> lines = new ArrayList<>();
        long notDuePrincipal = rows.stream().filter(r -> r.dueDate().isAfter(baseDate))
                .mapToLong(Row::principalDue).sum();
        boolean firstNotDue = true;
        for (Row r : rows) {
            if (!r.dueDate().isAfter(baseDate)) {
                // 약정 상환일이 지난 회차: 미납 원리금 전체에 지연배상금을 붙인다.
                long base = r.principalDue() + r.interestDue();
                long days = ChronoUnit.DAYS.between(r.dueDate(), baseDate);
                lines.add(new Payoff.Line(r.seq(), r.dueDate(), "OVERDUE", r.principalDue(), r.interestDue(),
                        base, days, dailyAmount(base, lateRate, r.dueDate(), baseDate)));
            } else if (accelerated) {
                // 기한의 이익을 상실한 대출의 남은 회차: 원금은 모두 갚아야 하고, 이자는 직전 상환일부터 기준일까지만 받는다.
                long interest = 0;
                if (firstNotDue) {
                    LocalDate from = previousDueDate(loanNo, r.seq(), loan.loanDate());
                    interest = dailyAmount(notDuePrincipal, loan.annualRate(), from, baseDate);
                    firstNotDue = false;
                }
                long late = 0;
                long days = 0;
                if (loan.loanAmount() >= LATE_CHARGE_LIMIT_AMOUNT) {
                    days = ChronoUnit.DAYS.between(loan.accelDate(), baseDate);
                    late = dailyAmount(r.principalDue(), lateRate, loan.accelDate(), baseDate);
                }
                lines.add(new Payoff.Line(r.seq(), r.dueDate(), "NOT_DUE", r.principalDue(), interest,
                        late > 0 ? r.principalDue() : 0, days, late));
            }
        }
        return new Payoff(loanNo, loan.status(), baseDate, lines,
                lines.stream().mapToLong(Payoff.Line::lateCharge).sum(),
                lines.stream().mapToLong(Payoff.Line::interest).sum(),
                lines.stream().mapToLong(Payoff.Line::principal).sum());
    }

    /** from 다음 날부터 to까지 하루씩 금액 × 율 ÷ 그해 일수를 더하고, 원 미만은 버린다. */
    static long dailyAmount(long amount, BigDecimal annualRate, LocalDate from, LocalDate to) {
        BigDecimal sum = BigDecimal.ZERO;
        for (LocalDate d = from.plusDays(1); !d.isAfter(to); d = d.plusDays(1)) {
            sum = sum.add(BigDecimal.valueOf(amount).multiply(annualRate)
                    .divide(BigDecimal.valueOf(d.lengthOfYear()), 10, RoundingMode.DOWN));
        }
        return sum.setScale(0, RoundingMode.DOWN).longValue();
    }

    private LocalDate previousDueDate(String loanNo, int seq, LocalDate loanDate) {
        return jdbc.sql("SELECT due_date FROM loan_schedule WHERE loan_no = ? AND seq = ?")
                .params(loanNo, seq - 1).query(LocalDate.class).optional().orElse(loanDate);
    }
}
