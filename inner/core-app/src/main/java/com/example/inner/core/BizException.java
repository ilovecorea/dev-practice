package com.example.inner.core;

/** 업무 규칙에 맞지 않아 거래를 거절할 때 던진다. 트랜잭션은 롤백된다. */
public class BizException extends RuntimeException {
    private final ErrorCode code;
    private final String detail;

    public BizException(ErrorCode code, String detail) {
        super(code.name() + " " + code.message() + (detail == null ? "" : " " + detail));
        this.code = code;
        this.detail = detail;
    }

    public ErrorCode code() {
        return code;
    }

    public String detail() {
        return detail;
    }
}
