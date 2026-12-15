package com.example.core.common;

/** 요청 헤더를 그대로 돌려주고, 처리 결과 코드와 메시지, 응답 본문을 붙인다. */
public record TxResponse(TxHeader header, String resultCode, String resultMessage, Object body) {

    public static TxResponse ok(TxHeader header, Object body) {
        return new TxResponse(header, "0000", "정상 처리되었습니다", body);
    }

    public static TxResponse fail(TxHeader header, ErrorCode code, Object... args) {
        return new TxResponse(header, code.code(), code.message(args), null);
    }

    public static TxResponse fail(TxHeader header, String code, String message) {
        return new TxResponse(header, code, message, null);
    }
}
