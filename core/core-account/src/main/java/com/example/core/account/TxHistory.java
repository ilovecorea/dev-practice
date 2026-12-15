package com.example.core.account;

/** 거래 내역 한 행 가운데 망 취소에 필요한 값. */
public record TxHistory(String accountNo, String dcType, long amount) {
}
