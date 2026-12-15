package com.example.demo.client;

// 외부 API 의 오류 응답을 담는 업무 예외. 메시지에 상태 코드와 응답 본문을 넣는다.
public class RateApiException extends RuntimeException {

	private final int status;

	public RateApiException(int status, String body) {
		super("환율 API 오류 status=" + status + " body=" + body);
		this.status = status;
	}

	public int status() {
		return status;
	}
}
