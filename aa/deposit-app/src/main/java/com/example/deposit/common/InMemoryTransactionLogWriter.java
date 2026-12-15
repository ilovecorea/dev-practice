package com.example.deposit.common;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** 거래 로그의 실습용 구현. 운영에서는 거래 로그 테이블에 INSERT 한다. */
public class InMemoryTransactionLogWriter implements TransactionLogWriter {

    private final List<TransactionLog> logs = new CopyOnWriteArrayList<>();

    @Override
    public void write(TransactionLog log) {
        logs.add(log);
    }

    public List<TransactionLog> findAll() {
        return List.copyOf(logs);
    }
}
