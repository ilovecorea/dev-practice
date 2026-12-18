package com.example.inner.core;

import java.util.Map;

/** 거래 요청. 헤더와 거래마다 다른 본문으로 나뉜다. */
public record TxRequest(TxHeader header, Map<String, Object> body) {
}
