package com.example.deposit.account;

/** 업무 규칙 위반. 채널계는 code 로 고객에게 보여 줄 안내를 고른다. */
public class DepositException extends RuntimeException {

    private final String code;

    public DepositException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String code() {
        return code;
    }
}
