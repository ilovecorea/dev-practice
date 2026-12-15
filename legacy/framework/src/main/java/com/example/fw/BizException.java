package com.example.fw;

/** 업무 오류. 응답 코드와 메시지를 함께 가진다. */
public class BizException extends RuntimeException {
    private final String code;

    public BizException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
