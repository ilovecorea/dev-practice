package com.example.demo.settlement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.batch.core.launch.JobInstanceAlreadyCompleteException;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import com.example.demo.DemoApplication;

// 원고의 "작업 실행" 절을 테스트로 옮겼다. java -jar 로 실행하는 대신 같은 인자로 앱을 띄우고,
// DemoApplication.main 과 같이 SpringApplication.exit() 로 종료 코드를 얻는다(테스트에서는 System.exit 를 부르지 않는다).
// 실행 이력이 이어져야 하므로 테스트 순서를 정했다.
@Testcontainers
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class JobRunTest {

	@Container
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-alpine");

	@TempDir
	static Path dir;

	static int run(String... jobArgs) {
		String[] args = new String[jobArgs.length + 3];
		args[0] = "--spring.datasource.url=" + postgres.getJdbcUrl();
		args[1] = "--spring.datasource.username=" + postgres.getUsername();
		args[2] = "--spring.datasource.password=" + postgres.getPassword();
		System.arraycopy(jobArgs, 0, args, 3, jobArgs.length);
		return SpringApplication.exit(new SpringApplicationBuilder(DemoApplication.class).run(args));
	}

	static JdbcTemplate jdbc() {
		return new JdbcTemplate(
				new DriverManagerDataSource(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword()));
	}

	@Test
	@Order(1)
	void 첫_실행은_1000건을_읽어_4건을_걸러내고_996건을_쓴다() {
		int exit = run("settleDate=2026-12-14,java.time.LocalDate", "inputFile=data/orders-20261214.csv");

		assertThat(exit).isZero();
		Map<String, Object> sum = jdbc().queryForMap("select count(*) as cnt, sum(amount)::bigint as amount, sum(fee)::bigint as fee from settlement");
		assertThat(sum).containsEntry("cnt", 996L).containsEntry("amount", 23989800L).containsEntry("fee", 719694L);
		Map<String, Object> step = jdbc().queryForMap(
				"select read_count, filter_count, write_count, commit_count, rollback_count from batch_step_execution where step_name = 'settleStep'");
		assertThat(step).containsEntry("read_count", 1000L).containsEntry("filter_count", 4L)
			.containsEntry("write_count", 996L).containsEntry("commit_count", 10L).containsEntry("rollback_count", 0L);
	}

	@Test
	@Order(2)
	void 같은_파라미터로_다시_실행하면_JobInstanceAlreadyCompleteException() {
		assertThatThrownBy(() -> run("settleDate=2026-12-14,java.time.LocalDate", "inputFile=data/orders-20261214.csv"))
			.hasRootCauseInstanceOf(JobInstanceAlreadyCompleteException.class);
	}

	@Test
	@Order(3)
	void 파일이_없으면_FAILED_로_끝나고_종료_코드는_5() throws Exception {
		Path file = dir.resolve("orders-20261215.csv");
		int exit = run("settleDate=2026-12-15,java.time.LocalDate", "inputFile=" + file);
		assertThat(exit).isEqualTo(5);

		// 파일을 만든 뒤 같은 파라미터로 다시 실행하면, 이미 완료된 clearStep 은 건너뛰고 settleStep 만 실행한다.
		List<String> lines = Files.readAllLines(Path.of("data/orders-20261214.csv"));
		List<String> renamed = new java.util.ArrayList<>();
		renamed.add(lines.getFirst());
		lines.stream().skip(1).map((line) -> "P" + line.substring(1)).forEach(renamed::add);
		Files.write(file, renamed);

		int again = run("settleDate=2026-12-15,java.time.LocalDate", "inputFile=" + file);
		assertThat(again).isZero();
		List<String> steps = jdbc().queryForList("""
				select s.step_name from batch_step_execution s
				where s.job_execution_id = (select max(job_execution_id) from batch_job_execution)
				order by s.step_execution_id""", String.class);
		assertThat(steps).containsExactly("settleStep");
		assertThat(jdbc().queryForObject("select count(*) from settlement where settle_date = date '2026-12-15'", Long.class))
			.isEqualTo(996L);
	}
}
