package com.example.demo.settlement;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.IntPredicate;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import com.example.demo.DemoApplication;

// 10편 "실패한 작업의 재시작" 절. 원고는 이 절을 9편 코드 그대로 실행하므로 이 폴더에 두었다.
// 입력 파일은 원고의 sed 명령과 같게 data/orders-20261214.csv 에서 주문 번호의 첫 글자와 551번째 줄의 금액을 바꿔 만든다.
@Testcontainers
class RestartTest {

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
	void 실패한_작업은_같은_파라미터로_재시작하면_커밋한_위치부터_이어서_처리한다() throws Exception {
		Path file = file("orders-20261221.csv", 'F', (n) -> n == 551);
		String[] args = { "settleDate=2026-12-21,java.time.LocalDate", "inputFile=" + file };

		assertThat(run(args)).isEqualTo(5);
		assertThat(lastSettleStep()).containsEntry("status", "FAILED").containsEntry("read_count", 549L)
			.containsEntry("filter_count", 2L).containsEntry("write_count", 498L)
			.containsEntry("commit_count", 5L).containsEntry("rollback_count", 1L);
		assertThat(settled("2026-12-21")).isEqualTo(498);

		file("orders-20261221.csv", 'F', (n) -> false);
		assertThat(run(args)).isZero();
		assertThat(lastSettleStep()).containsEntry("status", "COMPLETED").containsEntry("read_count", 500L)
			.containsEntry("write_count", 498L).containsEntry("commit_count", 5L);
		assertThat(jdbc().queryForMap(
				"select count(*) as cnt, count(distinct order_id) as distinct_cnt from settlement where settle_date = date '2026-12-21'"))
			.containsEntry("cnt", 996L).containsEntry("distinct_cnt", 996L);
	}

}
