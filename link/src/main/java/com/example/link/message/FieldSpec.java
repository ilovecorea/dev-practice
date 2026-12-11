package com.example.link.message;

/**
 * 3편 "필드와 레이아웃 정의"에서 만든다. Layout 이 이 정의를 순서대로 읽어 전문을 만들고 파싱한다.
 * 8편의 일괄 파일 레코드도 같은 정의로 적는다.
 */
// 필드 하나의 정의: 이름, 한글 이름, 형식, 길이(바이트), 소수 자릿수
public record FieldSpec(String name, String label, FieldType type, int length, int scale) {

    public static FieldSpec number(String name, String label, int length) {
        return new FieldSpec(name, label, FieldType.NUMBER, length, 0);
    }

    // 길이는 정수 자릿수와 소수 자릿수를 더한 값이다. 소수점은 전문에 넣지 않는다.
    public static FieldSpec decimal(String name, String label, int intDigits, int fracDigits) {
        return new FieldSpec(name, label, FieldType.DECIMAL, intDigits + fracDigits, fracDigits);
    }

    // 날짜와 시각은 yyyyMMddHHmmss 14자리 숫자로 보낸다.
    public static FieldSpec datetime(String name, String label) {
        return new FieldSpec(name, label, FieldType.DATETIME, 14, 0);
    }

    public static FieldSpec text(String name, String label, int length) {
        return new FieldSpec(name, label, FieldType.TEXT, length, 0);
    }

    // 규격서에 적는 형식 표기
    public String format() {
        return switch (type) {
            case NUMBER, DATETIME -> "9(" + length + ")";
            case DECIMAL -> "9(" + (length - scale) + ")V9(" + scale + ")";
            case TEXT -> "X(" + length + ")";
        };
    }
}
