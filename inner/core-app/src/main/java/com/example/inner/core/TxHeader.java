package com.example.inner.core;

/**
 * 모든 거래 요청에 붙는 공통 헤더.
 * txCode: 거래 코드, channel: 채널 구분 코드, guid: 거래 고유번호, userId: 요청한 사용자(고객 번호 또는 직원 번호)
 */
public record TxHeader(String txCode, String channel, String guid, String userId) {
}
