package com.example.deposit.common;

import java.time.LocalDate;

/** CM-06 거래 로그 한 건. 계좌번호는 가리지 않고 저장한다. 거래 로그는 애플리케이션 로그가 아니라 DB에 남기는 기록이다. */
public record TransactionLog(String transactionNo, LocalDate transactionDate, String transactionCode,
        String accountNo, long amount, String resultCode) {
}
