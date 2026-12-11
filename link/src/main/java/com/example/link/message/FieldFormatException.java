package com.example.link.message;

/**
 * 2편 "필드를 만드는 클래스"에서 만든다. 보내는 쪽에서 전문을 만들 때 나는 오류다.
 * 값이 필드 길이를 넘거나, 음수이거나, 문자 집합에 없는 글자가 있을 때 Fields 와 Layout.encode 가 던진다.
 */
// 값을 전문 필드 형식으로 바꿀 수 없을 때 던지는 예외
public class FieldFormatException extends RuntimeException {

    public FieldFormatException(String message) {
        super(message);
    }
}
