package com.example.demo.client;

// 외부 API 의 5xx 응답. 다시 호출하면 성공할 수 있으므로 재시도 대상으로 쓴다.
public class RateServerException extends RateApiException {

	public RateServerException(int status, String body) {
		super(status, body);
	}
}
