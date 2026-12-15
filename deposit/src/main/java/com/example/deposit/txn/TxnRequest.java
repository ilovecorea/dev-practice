package com.example.deposit.txn;

import java.time.LocalDate;

/** 입금 또는 출금 요청. channel 은 01 창구, 02 자동화기기, 03 인터넷뱅킹이다. */
public record TxnRequest(String accountNo, long amount, String channel, String memo, LocalDate bizDate) {
}
