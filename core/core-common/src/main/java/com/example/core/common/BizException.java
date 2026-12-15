package com.example.core.common;

/**
 * 업무 규칙 위반. RuntimeException 이라서 던지면 트랜잭션이 롤백된다.
 * 오류 코드와 메시지 인자만 담고, 스택 트레이스는 로그에 남기지 않는다.
 */
public class BizException extends RuntimeException {

    private final ErrorCode errorCode;

    public BizException(ErrorCode errorCode, Object... args) {
        super(errorCode.message(args), null, false, false);
        this.errorCode = errorCode;
    }

    public ErrorCode errorCode() {
        return errorCode;
    }
}
