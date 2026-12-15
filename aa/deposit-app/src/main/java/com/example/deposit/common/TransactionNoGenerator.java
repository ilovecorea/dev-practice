package com.example.deposit.common;

/** CM-04 거래번호 채번. 거래번호는 거래일자 8자리와 일련번호 7자리를 이은 15자리 숫자다. */
public interface TransactionNoGenerator {

    /** 다음 거래번호. 같은 거래일자 안에서 겹치지 않는다. */
    String next();
}
