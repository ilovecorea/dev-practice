package com.example.inner.core;

import java.util.Map;

/** 거래 응답. resultCode 가 0000 이면 정상이다. */
public record TxResponse(TxHeader header, String resultCode, String message, Map<String, Object> body) {

    public static TxResponse ok(TxHeader header, Map<String, Object> body) {
        return new TxResponse(header, "0000", "정상 처리", body);
    }

    public static TxResponse error(TxHeader header, ErrorCode code, String detail) {
        return new TxResponse(header, code.name(), code.message() + (detail == null ? "" : " (" + detail + ")"), Map.of());
    }
}
