package com.example.deposit.common;

/** 업무 규칙을 어긴 요청에 던지는 예외. 사용자에게 오류 코드와 메시지를 그대로 보여 준다. */
public class BizException extends RuntimeException {

    private final ErrorCode errorCode;

    public BizException(ErrorCode errorCode) {
        super(errorCode.code());
        this.errorCode = errorCode;
    }

    public ErrorCode errorCode() { return errorCode; }
}
