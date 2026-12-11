package com.example.link.message;

/**
 * 3편 "변환 오류 확인"에서 쓴다. 받는 쪽에서 전문을 읽을 때 나는 오류다.
 * 전문 길이가 레이아웃과 다르거나, 숫자 필드에 숫자가 아닌 값이 있거나, 문자 집합으로 읽을 수 없을 때 던진다.
 * 4편의 길이 헤더 검사(FrameCodec)와 8편의 일괄 파일 검증(BatchFile)도 이 예외를 쓴다.
 */
// 받은 전문을 레이아웃대로 읽을 수 없을 때 던지는 예외
public class MessageFormatException extends RuntimeException {

    public MessageFormatException(String message) {
        super(message);
    }
}
