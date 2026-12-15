package com.example.demo.web;

import org.springframework.boot.availability.AvailabilityChangeEvent;
import org.springframework.boot.availability.LivenessState;
import org.springframework.boot.availability.ReadinessState;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class DemoController {

	private final ApplicationEventPublisher publisher;

	DemoController(ApplicationEventPublisher publisher) {
		this.publisher = publisher;
	}

	// 정상 종료 실습용: 5초 걸리는 요청
	@GetMapping("/slow")
	String slow() throws InterruptedException {
		Thread.sleep(5000);
		return "done";
	}

	// readiness 를 REFUSING_TRAFFIC 으로 바꾼다. readiness probe 가 503 을 받는다.
	@PostMapping("/maintenance/on")
	String on() {
		AvailabilityChangeEvent.publish(this.publisher, this, ReadinessState.REFUSING_TRAFFIC);
		return "REFUSING_TRAFFIC";
	}

	// readiness 를 다시 ACCEPTING_TRAFFIC 으로 바꾼다.
	@PostMapping("/maintenance/off")
	String off() {
		AvailabilityChangeEvent.publish(this.publisher, this, ReadinessState.ACCEPTING_TRAFFIC);
		return "ACCEPTING_TRAFFIC";
	}

	// liveness 를 BROKEN 으로 바꾼다. 쿠버네티스는 liveness probe 실패로 컨테이너를 다시 시작한다.
	@PostMapping("/broken")
	String broken() {
		AvailabilityChangeEvent.publish(this.publisher, this, LivenessState.BROKEN);
		return "BROKEN";
	}
}
