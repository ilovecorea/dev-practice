package com.example.core.common;

import java.time.LocalDateTime;
import java.util.UUID;

/** 거래 하나를 처리하는 동안 모든 계층이 함께 쓰는 정보. bizDate 는 계정계 영업일(yyyyMMdd)이다. */
public record TxContext(String txId, String txCode, String channel, LocalDateTime startedAt, String bizDate) {

    /** 온라인 거래: 요청 헤더의 거래 고유번호를 그대로 쓴다. */
    public static TxContext of(TxHeader header, LocalDateTime now, String bizDate) {
        return new TxContext(header.guid(), header.txCode(), header.channel(), now, bizDate);
    }

    /** 배치처럼 요청 헤더가 없는 거래: 거래 고유번호를 새로 만든다. */
    public static TxContext start(String txCode, String channel) {
        return new TxContext(UUID.randomUUID().toString(), txCode, channel, LocalDateTime.now(), null);
    }
}
