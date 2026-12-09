package com.example.deposit;

/** 업무 규칙을 어긴 요청. 오류 코드로 원인을 구분한다. */
public class DepositException extends RuntimeException {

    /** 오류 코드. E100 계좌 없음, E101 잔액 부족, E102 해지된 계좌. */
    private final String code;

    public DepositException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String code() {
        return code;
    }
}
