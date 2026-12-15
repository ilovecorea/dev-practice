package com.example.loanapp;

import java.time.LocalDate;

/** 상환 스케줄의 한 회차. 금액은 모두 원 단위 정수다. */
public record Installment(int seq, LocalDate dueDate, long principal, long interest, long balanceAfter) {

    public long payment() {
        return principal + interest;
    }
}
