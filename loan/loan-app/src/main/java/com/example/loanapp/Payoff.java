package com.example.loanapp;

import java.time.LocalDate;
import java.util.List;

/** 기준일에 갚아야 할 금액. 회차마다 원금, 이자, 지연배상금을 나눠 담는다. */
public record Payoff(String loanNo, String status, LocalDate baseDate, List<Line> lines,
                     long lateCharge, long interest, long principal) {

    /** kind는 OVERDUE(약정 상환일이 지난 회차) 또는 NOT_DUE(약정 상환일이 오지 않은 회차)다. */
    public record Line(int seq, LocalDate dueDate, String kind, long principal, long interest,
                       long lateChargeBase, long lateDays, long lateCharge) {
    }

    public long total() {
        return lateCharge + interest + principal;
    }
}
