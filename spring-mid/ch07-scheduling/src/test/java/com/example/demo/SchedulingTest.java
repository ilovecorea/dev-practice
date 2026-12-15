package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

// 원고의 "작업 주기 설정"과 "스케줄러 스레드" 절. 프로필 하나로 앱을 띄워 몇 초 동안 로그를 모은 뒤 시각을 비교한다.
@ExtendWith(OutputCaptureExtension.class)
class SchedulingTest {

	static LogLines run(CapturedOutput output, long millis, String... args) throws Exception {
		try (var context = new SpringApplicationBuilder(DemoApplication.class).web(WebApplicationType.NONE).run(args)) {
			Thread.sleep(millis);
		}
		return LogLines.of(output.getOut());
	}

	static long gap(List<LogLines.Line> lines, int from) {
		return Duration.between(lines.get(from).time(), lines.get(from + 1).time()).toMillis();
	}

	@Test
	void fixedRate는_시작_시각_기준으로_2초마다_시작한다(CapturedOutput output) throws Exception {
		var starts = run(output, 4500, "--spring.profiles.active=rate").containing("fixedRate 시작");
		assertThat(starts).hasSizeGreaterThanOrEqualTo(3);
		assertThat(gap(starts, 0)).isBetween(1900L, 2100L);
	}

	@Test
	void fixedDelay는_종료_시각부터_2초_뒤에_시작한다(CapturedOutput output) throws Exception {
		var starts = run(output, 4500, "--spring.profiles.active=delay").containing("fixedDelay 시작");
		assertThat(starts).hasSizeGreaterThanOrEqualTo(2);
		// 작업 1.5초 + 간격 2초
		assertThat(gap(starts, 0)).isBetween(3400L, 3700L);
	}

	@Test
	void 주기보다_오래_걸리면_겹치지_않고_끝나자마자_다시_시작한다(CapturedOutput output) throws Exception {
		var logs = run(output, 5800, "--spring.profiles.active=overrun");
		var ends = logs.containing("overrun 끝");
		var starts = logs.containing("overrun 시작");
		assertThat(ends).hasSizeGreaterThanOrEqualTo(2);
		assertThat(Duration.between(ends.get(0).time(), starts.get(1).time()).toMillis()).isBetween(0L, 100L);
		assertThat(gap(starts, 0)).isBetween(2400L, 2700L);
	}

	@Test
	void 스레드가_하나면_report_가_도는_동안_heartbeat_가_밀린다(CapturedOutput output) throws Exception {
		var logs = run(output, 7000, "--spring.profiles.active=block");
		var start = logs.first("report 시작").time();
		var end = logs.first("report 끝").time();
		var heartbeats = logs.containing("heartbeat");
		assertThat(heartbeats).noneMatch((line) -> line.time().isAfter(start) && line.time().isBefore(end));
		// report 가 끝난 직후에 밀린 heartbeat 가 한꺼번에 실행된다.
		assertThat(heartbeats.stream().filter((line) -> Duration.between(end, line.time()).abs().toMillis() < 50))
			.hasSizeGreaterThanOrEqualTo(3);
	}

	@Test
	void 스레드를_늘리면_heartbeat_가_밀리지_않는다(CapturedOutput output) throws Exception {
		var logs = run(output, 7000, "--spring.profiles.active=block", "--spring.task.scheduling.pool.size=2");
		var start = logs.first("report 시작").time();
		var end = logs.first("report 끝").time();
		assertThat(logs.containing("heartbeat").stream()
			.filter((line) -> line.time().isAfter(start) && line.time().isBefore(end)))
			.hasSizeGreaterThanOrEqualTo(3);
	}

	@Test
	void 작업이_예외를_던져도_다음_주기에_다시_실행한다(CapturedOutput output) throws Exception {
		var logs = run(output, 3500, "--spring.profiles.active=fail");
		assertThat(logs.containing("fail 실행")).hasSizeGreaterThanOrEqualTo(3);
		assertThat(logs.containing("Unexpected error occurred in scheduled task")).hasSizeGreaterThanOrEqualTo(2);
		assertThat(output.getOut()).contains("java.lang.IllegalStateException: 집계 실패 1");
	}
}
