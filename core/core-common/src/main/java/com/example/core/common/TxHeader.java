package com.example.core.common;

/** 모든 거래 요청에 붙는 공통 헤더. */
public record TxHeader(String txCode, String channel, String guid) {
}
