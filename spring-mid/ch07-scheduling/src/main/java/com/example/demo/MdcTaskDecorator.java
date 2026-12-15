package com.example.demo;

import java.util.Map;

import org.slf4j.MDC;
import org.springframework.core.task.TaskDecorator;
import org.springframework.stereotype.Component;

// TaskDecorator 빈을 등록하면 Spring Boot 가 자동 구성한 실행기에 적용된다.
// 작업을 제출한 스레드의 MDC 를 복사해 두었다가, 작업 스레드에서 실행하기 전에 넣고 끝나면 지운다.
@Component
public class MdcTaskDecorator implements TaskDecorator {

	@Override
	public Runnable decorate(Runnable runnable) {
		Map<String, String> context = MDC.getCopyOfContextMap();
		return () -> {
			if (context != null) {
				MDC.setContextMap(context);
			}
			try {
				runnable.run();
			}
			finally {
				MDC.clear();
			}
		};
	}
}
