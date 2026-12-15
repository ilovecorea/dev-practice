package com.example.core.common;

/**
 * 오류 코드 목록. 코드 첫 글자로 구분한다.
 * C: 공통(헤더, 거래 코드, 채널), A: 계좌 업무, S: 시스템.
 * 업무 오류(BIZ)는 메시지를 그대로 응답하고, 시스템 오류(SYS)는 상세 내용을 로그에만 남긴다.
 */
public enum ErrorCode {

    C001("C001", Type.BIZ, "공통 헤더가 올바르지 않습니다"),
    C002("C002", Type.BIZ, "등록되지 않은 거래 코드입니다: %s"),
    C003("C003", Type.BIZ, "이 채널에서 요청할 수 없는 거래입니다: %s"),
    C004("C004", Type.BIZ, "다른 거래에 쓴 거래 고유번호입니다: %s"),
    C005("C005", Type.BIZ, "영업일이 아니라서 이 채널에서 거래할 수 없습니다: %s"),
    C006("C006", Type.BIZ, "거래 가능 시간이 아닙니다. 거래 가능 시간은 %s~%s 입니다"),
    C007("C007", Type.BIZ, "요청한 영업일과 현재 영업일이 다릅니다. 요청 %s, 현재 %s"),

    A001("A001", Type.BIZ, "계좌가 없습니다: %s"),
    A002("A002", Type.BIZ, "잔액이 부족합니다"),
    A003("A003", Type.BIZ, "금액은 0보다 커야 합니다: %s"),
    A004("A004", Type.BIZ, "같은 계좌로 이체할 수 없습니다"),
    A005("A005", Type.BIZ, "계좌번호 형식이 올바르지 않습니다: %s"),
    A006("A006", Type.BIZ, "계좌번호 검증 숫자가 맞지 않습니다: %s"),
    A007("A007", Type.BIZ, "취소할 수 없습니다. 입금된 돈이 이미 출금되었습니다"),

    S001("S001", Type.SYS, "처리 중 오류가 발생했습니다. 거래 고유번호로 문의해 주세요"),
    S002("S002", Type.SYS, "처리 시간이 초과되었습니다. 결과를 확인한 뒤 다시 요청해 주세요"),
    S003("S003", Type.SYS, "다른 거래가 처리 중입니다. 잠시 뒤 다시 요청해 주세요");

    public enum Type { BIZ, SYS }

    private final String code;
    private final Type type;
    private final String message;

    ErrorCode(String code, Type type, String message) {
        this.code = code;
        this.type = type;
        this.message = message;
    }

    public String code() {
        return code;
    }

    public Type type() {
        return type;
    }

    public String message(Object... args) {
        return args.length == 0 ? message : message.formatted(args);
    }
}
