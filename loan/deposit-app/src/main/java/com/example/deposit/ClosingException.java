package com.example.deposit;

/** 마감 작업을 시작할 수 없을 때 던진다. code는 응답 본문에 그대로 실어 보낸다. */
public class ClosingException extends RuntimeException {

    private final String code;

    public ClosingException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String code() {
        return code;
    }
}
