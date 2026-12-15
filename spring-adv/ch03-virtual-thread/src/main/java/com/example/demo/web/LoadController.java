package com.example.demo.web;

import java.util.concurrent.ThreadLocalRandom;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
class LoadController {

	private static final Logger log = LoggerFactory.getLogger(LoadController.class);

	private final RestClient restClient;

	// /io-sync 에서 요청마다 하나를 골라 잠그는 잠금 객체 1024개
	private final Object[] locks = new Object[1024];

	{
		for (int i = 0; i < this.locks.length; i++) {
			this.locks[i] = new Object();
		}
	}

	LoadController(RestClient.Builder builder, @Value("${downstream.url}") String downstreamUrl) {
		this.restClient = builder.baseUrl(downstreamUrl).build();
	}

	// 요청을 처리한 스레드를 돌려준다. 가상 스레드인지 로그에도 남긴다.
	@GetMapping("/thread")
	String thread() {
		Thread t = Thread.currentThread();
		log.info("virtual={}", t.isVirtual());
		return t.toString();
	}

	// 외부 호출을 기다리는 요청: 하위 서비스의 /delay 를 200밀리초 기다린다.
	@GetMapping("/io")
	String io() {
		return this.restClient.get().uri("/delay?ms=200").retrieve().body(String.class);
	}

	// synchronized 블록 안에서 기다리는 요청. Java 21 에서는 가상 스레드가 캐리어 스레드에 고정된다.
	@GetMapping("/io-sync")
	String ioSync() throws InterruptedException {
		Object lock = this.locks[ThreadLocalRandom.current().nextInt(this.locks.length)];
		synchronized (lock) {
			Thread.sleep(200);
		}
		return "ok";
	}

	// ms 밀리초 기다린 뒤 응답한다.
	@GetMapping("/delay")
	String delay(@RequestParam long ms) throws InterruptedException {
		Thread.sleep(ms);
		return "ok";
	}

	// 계산만 하는 요청
	@GetMapping("/cpu")
	String cpu() {
		long x = 0;
		for (int i = 0; i < 30_000_000; i++) {
			x += Long.numberOfTrailingZeros(i ^ x) + i % 7;
		}
		return Long.toString(x);
	}
}
