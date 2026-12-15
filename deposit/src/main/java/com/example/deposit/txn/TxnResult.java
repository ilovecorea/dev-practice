package com.example.deposit.txn;

/** 처리한 거래의 거래번호, 계좌별 거래 순번, 거래 후 잔액. */
public record TxnResult(long txnNo, int txnSeq, long balanceAfter) {
}
