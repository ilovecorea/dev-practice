package com.example.inner.core;

/** 계정계가 돌려주는 오류 코드. E0: 요청 형식, E1: 계좌와 잔액, E2: 채널 통제 */
public enum ErrorCode {
    E001("필수 항목이 없거나 형식이 틀립니다"),
    E002("등록되지 않은 거래 코드입니다"),
    E101("계좌가 없습니다"),
    E102("거래할 수 없는 계좌 상태입니다"),
    E103("잔액이 부족합니다"),
    E104("출금 계좌와 입금 계좌가 같습니다"),
    E201("거래 가능 시간이 아닙니다"),
    E202("1회 이체 한도를 넘었습니다"),
    E203("1일 이체 한도를 넘었습니다"),
    E204("마감 작업 중이라 거래할 수 없습니다"),
    E205("사용이 중지된 채널입니다");

    private final String message;

    ErrorCode(String message) {
        this.message = message;
    }

    public String message() {
        return message;
    }
}
