package com.example.customer;

/** 고객 원장의 업무 오류. code는 응답에 그대로 싣는다. */
public class CustomerException extends RuntimeException {

    private final String code;

    public CustomerException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String code() {
        return code;
    }
}
