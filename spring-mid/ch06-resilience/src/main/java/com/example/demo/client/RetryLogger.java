package com.example.demo.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.resilience.retry.MethodRetryEvent;
import org.springframework.stereotype.Component;

// @Retryable 메서드가 예외를 던질 때마다 발행되는 MethodRetryEvent 를 로그로 남긴다.
// 재시도로 결국 성공해 사용자에게 보이지 않는 실패도 이 로그로 알 수 있다.
@Component
public class RetryLogger {

	private static final Logger log = LoggerFactory.getLogger(RetryLogger.class);

	@EventListener
	public void onRetry(MethodRetryEvent event) {
		log.warn("메서드 실패 method={} exception={} 재시도 중단={}", event.getMethod().getName(),
				event.getFailure().getClass().getSimpleName(), event.isRetryAborted());
	}
}
