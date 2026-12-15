package com.example.loanapp;

import java.time.LocalDate;

/** 아직 다 갚지 않은 회차. interestDue와 principalDue는 남은 금액이다. */
public record DueInstallment(String loanNo, int seq, LocalDate dueDate, String accountNo,
                             long interestDue, long principalDue) {

    public long totalDue() {
        return interestDue + principalDue;
    }
}
