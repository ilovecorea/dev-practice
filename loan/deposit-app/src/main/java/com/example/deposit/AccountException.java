package com.example.deposit;

/** 계좌 업무 오류. code는 응답 본문에 그대로 실어 보낸다. */
public class AccountException extends RuntimeException {

    private final String code;

    public AccountException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String code() {
        return code;
    }
}
