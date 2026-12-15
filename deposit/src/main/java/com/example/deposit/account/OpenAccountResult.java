package com.example.deposit.account;

import java.time.LocalDate;

public record OpenAccountResult(
        String accountNo,
        long customerNo,
        boolean newCustomer,
        LocalDate openDate,
        LocalDate maturityDate) {
}
