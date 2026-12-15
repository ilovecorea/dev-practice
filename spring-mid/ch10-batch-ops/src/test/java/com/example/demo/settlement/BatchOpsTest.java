package com.example.demo.settlement;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntPredicate;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import com.example.demo.DemoApplication;

// 원고의 java -jar 실행을 같은 인자로 앱을 띄우는 테스트로 옮겼다. 입력 파일은 원고의 sed, awk 명령과 같게
// data/orders-20261214.csv 에서 주문 번호의 첫 글자와 금액을 바꿔 임시 폴더에 만든다.
// 테스트마다 정산일이 달라 서로의 실행 이력에 영향을 주지 않는다.
// 원고 "실패한 작업의 재시작" 절은 건너뛰기를 넣기 전의 9편 코드로 실행한 것이라 ch09-batch 의 RestartTest 에 두었다.
// 이 폴더의 최종 설정에서는 551번째 줄이 건너뛰어지고 작업이 완료된다.
@Testcontainers
@ExtendWith(OutputCaptureExtension.class)
class BatchOpsTest {

	@Container
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-alpine");

	@TempDir
	static Path dir;

	static List<String> base;

	@BeforeAll
	static void load() throws IOException {
		base = Files.readAllLines(Path.of("data/orders-20261214.csv"));
	}

	// 주문 번호의 첫 글자를 prefix 로 바꾸고, broken 에 해당하는 줄(머리글이 1번 줄)의 금액을 abc 로 바꾼다.
	static Path file(String name, char prefix, IntPredicate broken) throws IOException {
		List<String> lines = new ArrayList<>();
		lines.add(base.getFirst());
		for (int i = 1; i < base.size(); i++) {
			String line = prefix + base.get(i).substring(1);
			if (broken.test(i + 1)) {
				line = line.replaceAll("[0-9]+$", "abc");
			}
			lines.add(line);
		}
		return Files.write(dir.resolve(name), lines);
	}

	static int run(String... args) {
		List<String> all = new ArrayList<>(List.of("--spring.datasource.url=" + postgres.getJdbcUrl(),
				"--spring.datasource.username=" + postgres.getUsername(),
				"--spring.datasource.password=" + postgres.getPassword()));
		all.addAll(List.of(args));
		return SpringApplication.exit(new SpringApplicationBuilder(DemoApplication.class).run(all.toArray(String[]::new)));
	}

	static JdbcTemplate jdbc() {
		return new JdbcTemplate(
				new DriverManagerDataSource(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword()));
	}

	// 마지막 실행의 settleStep 건수
	static Map<String, Object> lastSettleStep() {
		return jdbc().queryForMap("""
				select status, read_count, read_skip_count, filter_count, write_count, commit_count, rollback_count
				from batch_step_execution
				where step_name = 'settleStep' and job_execution_id = (select max(job_execution_id) from batch_job_execution)""");
	}

	static long settled(String date) {
		return jdbc().queryForObject("select count(*) from settlement where settle_date = cast(? as date)", Long.class, date);
	}

	@Test
	void 잘못된_줄_세_개는_건너뛰고_작업을_완료한다(CapturedOutput output) throws Exception {
		Path file = file("orders-20261222.csv", 'G', (n) -> Set.of(121, 551, 871).contains(n));

		assertThat(run("settleDate=2026-12-22,java.time.LocalDate", "inputFile=" + file)).isZero();
		assertThat(lastSettleStep()).containsEntry("status", "COMPLETED").containsEntry("read_count", 997L)
			.containsEntry("read_skip_count", 3L).containsEntry("filter_count", 4L)
			.containsEntry("write_count", 993L).containsEntry("commit_count", 10L).containsEntry("rollback_count", 0L);
		assertThat(output.getOut()).contains("건너뜀 줄=121 내용=G00120,C010,abc", "건너뜀 줄=551 내용=G00550,C025,abc",
				"건너뜀 줄=871 내용=G00870,C033,abc");
	}

	@Test
	void 건너뛴_줄이_한도_10을_넘으면_실패하고_재시작해도_앞에서_건너뛴_줄은_다시_읽지_않는다() throws Exception {
		IntPredicate twelve = (n) -> n >= 101 && (n - 101) % 80 == 0;
		Path file = file("orders-20261223.csv", 'H', twelve);
		String[] args = { "settleDate=2026-12-23,java.time.LocalDate", "inputFile=" + file };

		assertThat(run(args)).isEqualTo(5);
		assertThat(lastSettleStep()).containsEntry("status", "FAILED").containsEntry("read_count", 889L)
			.containsEntry("read_skip_count", 10L).containsEntry("filter_count", 2L)
			.containsEntry("write_count", 789L).containsEntry("commit_count", 8L).containsEntry("rollback_count", 1L);

		file("orders-20261223.csv", 'H', (n) -> false);
		assertThat(run(args)).isZero();
		assertThat(settled("2026-12-23")).isEqualTo(988);
	}

	@Test
	void 일시적인_오류는_1초_간격으로_두_번_더_시도해_성공한다(CapturedOutput output) throws Exception {
		Path file = file("orders-20261224.csv", 'J', (n) -> false);

		assertThat(run("settleDate=2026-12-24,java.time.LocalDate", "inputFile=" + file, "failTimes=2")).isZero();
		assertThat(lastSettleStep()).containsEntry("write_count", 996L).containsEntry("rollback_count", 0L);

		List<LocalTime> attempts = output.getOut().lines().filter((line) -> line.contains("주문 J00300 처리 시도"))
			.map((line) -> LocalTime.parse(line.substring(0, 12))).toList();
		assertThat(attempts).hasSize(3);
		assertThat(Duration.between(attempts.get(0), attempts.get(1)).toMillis()).isBetween(900L, 1300L);
	}

	@Test
	void 재시도를_모두_쓰면_NonSkippableProcessException으로_실패한다(CapturedOutput output) throws Exception {
		Path file = file("orders-20261225.csv", 'K', (n) -> false);

		assertThat(run("settleDate=2026-12-25,java.time.LocalDate", "inputFile=" + file, "failTimes=3")).isEqualTo(5);
		assertThat(output.getOut()).contains("주문 K00300 처리 시도 3회차")
			.doesNotContain("주문 K00300 처리 시도 4회차")
			.contains("NonSkippableProcessException");
	}

	@Test
	void 처리기를_네_스레드에서_동시에_실행해도_결과는_같다(CapturedOutput output) throws Exception {
		Path file = file("orders-20261227.csv", 'N', (n) -> false);

		assertThat(run("--settle.threads=4", "--settle.delay-ms=2", "settleDate=2026-12-27,java.time.LocalDate",
				"inputFile=" + file, "failTimes=1")).isZero();
		assertThat(lastSettleStep()).containsEntry("read_count", 1000L).containsEntry("write_count", 996L)
			.containsEntry("commit_count", 10L);
		// 시험용 실패 로그가 처리기 스레드(settle-N)에서 출력되었는지 본다.
		assertThat(output.getOut().lines().filter((line) -> line.contains("주문 N00300 처리 시도")))
			.allMatch((line) -> line.contains("settle-"));
	}

	@Test
	void 청크_크기를_바꾸면_커밋_횟수가_바뀐다() throws Exception {
		Path file = file("orders-20261228.csv", 'Q', (n) -> false);

		assertThat(run("--settle.chunk-size=250", "settleDate=2026-12-28,java.time.LocalDate", "inputFile=" + file)).isZero();
		assertThat(lastSettleStep()).containsEntry("write_count", 996L).containsEntry("commit_count", 4L);
	}
}
