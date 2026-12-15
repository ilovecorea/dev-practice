package com.example.core.common;

import java.util.Map;

/** 공통 헤더와 거래마다 다른 본문으로 이루어진 요청. */
public record TxRequest(TxHeader header, Map<String, Object> body) {
}
