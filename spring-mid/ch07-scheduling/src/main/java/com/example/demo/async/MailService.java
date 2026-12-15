package com.example.demo.async;

import java.util.concurrent.CompletableFuture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

// @Async 메서드는 Spring Boot 가 자동 구성한 실행기(applicationTaskExecutor, 스레드 이름 task-N)에서 실행된다.
// sendAll() 처럼 같은 클래스 안에서 호출하면 프록시를 거치지 않으므로 호출한 스레드에서 동기로 실행된다.
// 반환 타입이 void 인 메서드의 예외는 호출한 쪽에 전달되지 않고 ERROR 로그로만 남는다.
@Service
public class MailService {

	private static final Logger log = LoggerFactory.getLogger(MailService.class);

	@Async
	public void send(String orderId) {
		log.info("메일 발송 시작 orderId={}", orderId);
		sleep(1000);
		log.info("메일 발송 끝 orderId={}", orderId);
	}

	@Async
	public void sendFail(String orderId) {
		log.info("메일 발송 시작 orderId={}", orderId);
		throw new IllegalStateException("메일 서버 오류 orderId=" + orderId);
	}

	@Async
	public CompletableFuture<String> lookupPoint(String customerId) {
		log.info("포인트 조회 customerId={}", customerId);
		sleep(1000);
		return CompletableFuture.completedFuture(customerId + ":1200");
	}

	public void sendAll(String orderId) {
		log.info("sendAll 호출");
		send(orderId);
	}

	static void sleep(long millis) {
		try {
			Thread.sleep(millis);
		}
		catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
		}
	}
}
