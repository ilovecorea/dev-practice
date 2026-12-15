package com.example.loan;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** 같은 조건의 대출을 상환 방식 세 가지로 계산해 회차별 금액을 출력한다. */
public class ScheduleDemo {

    public static void main(String[] args) {
        long amount = 12_000_000;
        BigDecimal rate = new BigDecimal("0.06");
        int months = 12;
        LocalDate loanDate = LocalDate.of(2026, 1, 31);

        for (RepayMethod method : RepayMethod.values()) {
            List<Installment> schedule = ScheduleCalculator.calculate(method, amount, rate, months, loanDate);
            System.out.printf("[%s] %,d원, 연 %s%%, %d개월, 대출일 %s%n",
                    method.label(), amount, rate.movePointRight(2).stripTrailingZeros().toPlainString(), months, loanDate);
            System.out.println("회차  상환일        원금        이자      상환액     잔액");
            for (Installment i : schedule) {
                System.out.printf("%3d  %s %,11d %,9d %,11d %,11d%n",
                        i.seq(), i.dueDate(), i.principal(), i.interest(), i.payment(), i.balanceAfter());
            }
            long totalInterest = schedule.stream().mapToLong(Installment::interest).sum();
            long totalPrincipal = schedule.stream().mapToLong(Installment::principal).sum();
            System.out.printf("합계 원금 %,d원, 이자 %,d원%n%n", totalPrincipal, totalInterest);
        }
    }
}
