package com.example.deposit.common;

/** 오류 코드. 업무 오류는 업무 약어(DEP), 시스템 오류는 SYS로 시작한다. */
public enum ErrorCode {

    ACCOUNT_NOT_FOUND("DEP-E001", 404, "계좌를 찾을 수 없습니다."),
    INSUFFICIENT_BALANCE("DEP-E002", 400, "잔액이 부족합니다."),
    INVALID_AMOUNT("DEP-E003", 400, "거래 금액이 올바르지 않습니다."),
    DEPOSIT_LIMIT_EXCEEDED("DEP-E004", 400, "1회 입금 한도를 넘었습니다."),
    SYSTEM_ERROR("SYS-E999", 500, "처리 중 오류가 발생했습니다. 잠시 후 다시 시도해 주십시오.");

    private final String code;
    private final int httpStatus;
    private final String message;

    ErrorCode(String code, int httpStatus, String message) {
        this.code = code;
        this.httpStatus = httpStatus;
        this.message = message;
    }

    public String code() { return code; }
    public int httpStatus() { return httpStatus; }
    public String message() { return message; }
}
