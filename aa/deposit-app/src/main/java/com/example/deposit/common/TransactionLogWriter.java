package com.example.deposit.common;

/** CM-06 거래 로그. 거래 처리 결과를 성공과 실패 모두 한 건씩 남긴다. */
public interface TransactionLogWriter {

    void write(TransactionLog log);
}
