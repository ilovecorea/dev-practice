package com.example.deposit.common;

/** 오류 응답. 오류 코드, 메시지, 거래 추적 ID만 담고 예외 이름과 스택 추적은 담지 않는다. */
public record ErrorResponse(String code, String message, String traceId) {
}
