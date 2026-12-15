package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// 11편 "로그 파일과 보관 기간", "max-history의 단위": 파일 크기 한도를 10KB 로 줄이고 예외 로그를 60번 남긴다.
class LogFileTest {

	static List<Path> archives(Path logs) throws IOException {
		try (Stream<Path> files = Files.list(logs)) {
			return files.filter(p -> p.getFileName().toString().endsWith(".gz")).sorted().toList();
		}
	}

	static void failSixtyTimes(RunningApp app) throws Exception {
		for (int i = 0; i < 60; i++) {
			app.get("/orders/3/fail");
		}
	}

	@Test
	void max_history는_압축_파일의_개수를_제한하지_않는다(@TempDir Path dir) throws Exception {
		Path logs = dir.resolve("logs");
		try (RunningApp app = new RunningApp("--logging.config=classpath:logback-file.xml",
				"--logging.file.name=" + logs.resolve("order.log"),
				"--logging.logback.rollingpolicy.max-file-size=10KB",
				"--logging.logback.rollingpolicy.max-history=3")) {
			failSixtyTimes(app);
		}
		List<Path> gz = archives(logs);
		gz.forEach(p -> System.out.println(p.getFileName()));
		// 글에서는 order.log.날짜.0.gz ~ .28.gz 의 29개가 생겼다. 개수는 스택 트레이스 길이에 따라 조금 달라진다.
		assertThat(Files.exists(logs.resolve("order.log"))).isTrue();
		assertThat(gz).hasSizeGreaterThan(3);
		assertThat(gz.getFirst().getFileName().toString()).matches("order\\.log\\.\\d{4}-\\d{2}-\\d{2}\\.\\d+\\.gz");
	}

	@Test
	void total_size_cap은_압축_파일의_전체_용량을_제한한다(@TempDir Path dir) throws Exception {
		Path logs = dir.resolve("logs");
		try (RunningApp app = new RunningApp("--logging.config=classpath:logback-file.xml",
				"--logging.file.name=" + logs.resolve("order.log"),
				"--logging.logback.rollingpolicy.max-file-size=10KB",
				"--logging.logback.rollingpolicy.total-size-cap=20KB")) {
			failSixtyTimes(app);
		}
		// Logback 은 압축과 삭제를 비동기로 하므로 잠시 기다린다.
		Thread.sleep(1000);
		List<Path> gz = archives(logs);
		gz.forEach(p -> System.out.println(p.getFileName()));
		long total = 0;
		long largest = 0;
		for (Path p : gz) {
			total += Files.size(p);
			largest = Math.max(largest, Files.size(p));
		}
		System.out.println("total bytes: " + total);
		// 글의 실습에서는 합계가 19,630바이트로 20KB 안이었다. 삭제는 다음 롤링 때 이전 파일 기준으로 하므로,
		// 실행에 따라 압축 파일 하나만큼 20KB 를 넘을 수 있다(이 테스트를 만들 때 21,245바이트를 한 번 확인).
		assertThat(total).isLessThanOrEqualTo(20 * 1024 + largest);
		// 번호가 작은(오래된) 압축 파일이 지워졌다.
		assertThat(logs.resolve("order.log." + java.time.LocalDate.now() + ".0.gz")).doesNotExist();
	}
}
