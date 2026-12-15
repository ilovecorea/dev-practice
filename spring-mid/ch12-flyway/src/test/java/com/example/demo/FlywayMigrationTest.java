package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.flywaydb.core.api.FlywayException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.flyway.autoconfigure.FlywayMigrationStrategy;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

// 원고의 java -jar 실행을 같은 인자로 앱을 띄우는 테스트로 옮겼다. 시나리오마다 빈 DB 를 새로 만든다.
// 원고에서 파일을 바꾸거나 추가하는 단계는, 필요한 마이그레이션 파일만 임시 폴더에 복사하고
// spring.flyway.locations 를 그 폴더로 바꿔 재현한다. 복사한 파일은 내용이 같으므로 체크섬도 같다.
@Testcontainers
@ExtendWith(OutputCaptureExtension.class)
class FlywayMigrationTest {

	@Container
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-alpine").withDatabaseName("shop")
		.withUsername("app")
		.withPassword("app");

	static final Path MIGRATION = Path.of("src/main/resources/db/migration");

	@TempDir
	Path dir;

	static String createDatabase(String name) throws Exception {
		postgres.execInContainer("psql", "-U", "app", "-d", "postgres", "-c", "create database " + name);
		return postgres.getJdbcUrl().replace("/shop", "/" + name);
	}

	static JdbcTemplate jdbc(String url) {
		return new JdbcTemplate(new DriverManagerDataSource(url, "app", "app"));
	}

	// 앱을 띄워 마이그레이션을 실행하고 닫는다. 웹 의존성이 없으므로 원고의 앱도 마이그레이션을 마치면 바로 종료한다.
	static void run(String url, Class<?>[] extra, String... args) {
		List<String> all = new ArrayList<>(List.of("--spring.datasource.url=" + url));
		all.addAll(List.of(args));
		List<Class<?>> sources = new ArrayList<>(List.of(DemoApplication.class));
		sources.addAll(List.of(extra));
		new SpringApplicationBuilder(sources.toArray(Class<?>[]::new)).web(WebApplicationType.NONE)
			.run(all.toArray(String[]::new))
			.close();
	}

	static void run(String url, String... args) {
		run(url, new Class<?>[0], args);
	}

	// 지정한 마이그레이션 파일만 임시 폴더에 복사하고 그 폴더를 가리키는 locations 인자를 돌려준다.
	String location(String... files) throws IOException {
		Path folder = Files.createTempDirectory(dir, "migration");
		for (String file : files) {
			Files.copy(MIGRATION.resolve(file), folder.resolve(file));
		}
		return "--spring.flyway.locations=filesystem:" + folder;
	}

	static List<Map<String, Object>> history(String url) {
		return jdbc(url).queryForList(
				"select installed_rank, version, description, type, script, checksum, success from flyway_schema_history order by installed_rank");
	}

	@Test
	void 빈_DB에_V1을_적용하고_새_버전만_추가로_실행한다(CapturedOutput output) throws Exception {
		String url = createDatabase("first12");

		run(url, location("V1__create_account.sql"));
		assertThat(output.getOut()).contains("Migrating schema \"public\" to version \"1 - create account\"");
		assertThat(history(url)).singleElement().satisfies((row) -> assertThat(row)
			.containsEntry("version", "1").containsEntry("description", "create account")
			.containsEntry("script", "V1__create_account.sql").containsEntry("checksum", -1298841347)
			.containsEntry("success", true));

		run(url, location("V1__create_account.sql", "V2__add_account_status.sql", "V3__insert_sample.sql"));
		assertThat(output.getOut()).contains("Successfully applied 2 migrations to schema \"public\", now at version v3");

		run(url, location("V1__create_account.sql", "V2__add_account_status.sql", "V3__insert_sample.sql"));
		assertThat(output.getOut()).contains("Schema \"public\" is up to date. No migration necessary.");
	}

	@Test
	void 적용한_파일을_바꾸면_체크섬이_달라져_시작하지_못하고_repair_는_체크섬만_고친다(CapturedOutput output) throws Exception {
		String url = createDatabase("checksum12");
		run(url, location("V1__create_account.sql"));

		Path changed = Files.createTempDirectory(dir, "changed");
		Files.writeString(changed.resolve("V1__create_account.sql"),
				Files.readString(MIGRATION.resolve("V1__create_account.sql")).replace("varchar(50)", "varchar(100)"));
		String changedLocation = "--spring.flyway.locations=filesystem:" + changed;

		assertThatThrownBy(() -> run(url, changedLocation)).hasMessageContaining("Validate failed");
		assertThat(output.getOut()).contains("Migration checksum mismatch for migration version 1",
				"-> Applied to database : -1298841347", "-> Resolved locally    : -2138297177");

		run(url, new Class<?>[] { RepairConfig.class }, changedLocation);
		assertThat(history(url).getFirst()).containsEntry("checksum", -2138297177);
		// repair 는 바뀐 SQL 을 실행하지 않으므로 열의 길이는 그대로 50이다.
		assertThat(jdbc(url).queryForObject(
				"select character_maximum_length from information_schema.columns where table_name='account' and column_name='owner_name'",
				Integer.class)).isEqualTo(50);
	}

	@Test
	void 낮은_버전을_나중에_추가하면_멈추고_out_of_order_로_한_번_적용한다(CapturedOutput output) throws Exception {
		String url = createDatabase("order12");
		run(url, location("V1__create_account.sql", "V2__add_account_status.sql", "V3__insert_sample.sql"));

		String withV21 = location("V1__create_account.sql", "V2__add_account_status.sql", "V2_1__add_account_memo.sql",
				"V3__insert_sample.sql");
		assertThatThrownBy(() -> run(url, withV21)).hasMessageContaining("Validate failed");
		assertThat(output.getOut()).contains("Detected resolved migration not applied to database: 2.1.");

		run(url, withV21, "--spring.flyway.out-of-order=true");
		assertThat(output.getOut()).contains("Migrating schema \"public\" to version \"2.1 - add account memo\" [out of order]");
	}

	@Test
	void 실패한_마이그레이션은_파일_단위로_롤백되고_고친_뒤_다시_실행한다(CapturedOutput output) throws Exception {
		String url = createDatabase("fail12");
		String base = location("V1__create_account.sql", "V2__add_account_status.sql", "V2_1__add_account_memo.sql",
				"V3__insert_sample.sql");
		// 원고는 V2.1 을 out-of-order 로 V3 뒤에 적용했지만, 여기서는 빈 DB 에 V2.1 까지 한꺼번에 적용한다.
		run(url, base);

		// 원고의 첫 V4 는 잔액이 10만 원 이상이라는 제약을 걸어, 시험 데이터(kim 10000)와 맞지 않아 실패한다.
		Path failing = Path.of(base.substring(base.indexOf(':') + 1));
		Files.writeString(failing.resolve("V4__create_transfer.sql"), Files
			.readString(MIGRATION.resolve("V4__create_transfer.sql")).replace("balance >= 0", "balance >= 100000"));
		assertThatThrownBy(() -> run(url, base)).isInstanceOf(Exception.class);
		assertThat(output.getOut()).contains("Changes successfully rolled back.",
				"ERROR: check constraint \"chk_balance\" of relation \"account\" is violated by some row");
		assertThat(history(url)).extracting((row) -> row.get("version")).containsExactly("1", "2", "2.1", "3");
		assertThat(jdbc(url).queryForObject("select to_regclass('public.transfer') is null", Boolean.class)).isTrue();

		// 고친 V4 와 반복 마이그레이션 파일을 넣어 다시 실행한다.
		String fixed = location("V1__create_account.sql", "V2__add_account_status.sql", "V2_1__add_account_memo.sql",
				"V3__insert_sample.sql", "V4__create_transfer.sql", "R__account_summary_view.sql");
		run(url, fixed);
		assertThat(output.getOut()).contains("Migrating schema \"public\" to version \"4 - create transfer\"",
				"Migrating schema \"public\" with repeatable migration \"account summary view\"");

		// 파일을 바꾸지 않으면 반복 마이그레이션도 다시 실행하지 않는다.
		run(url, fixed);
		assertThat(history(url)).hasSize(6);
		assertThat(history(url).getLast()).containsEntry("version", null).containsEntry("type", "SQL");
	}

	@Test
	void 기존_DB는_baseline_on_migrate_로_기준_버전을_기록한_뒤_높은_버전만_실행한다(CapturedOutput output) throws Exception {
		String url = createDatabase("legacy12");
		jdbc(url).execute("create table account (id bigserial primary key, owner_name varchar(50) not null, balance bigint not null default 0)");
		jdbc(url).execute("insert into account (owner_name, balance) values ('park', 5000)");
		String withoutV5 = location("V1__create_account.sql", "V2__add_account_status.sql", "V2_1__add_account_memo.sql",
				"V3__insert_sample.sql", "V4__create_transfer.sql", "R__account_summary_view.sql");

		assertThatThrownBy(() -> run(url, withoutV5)).hasRootCauseInstanceOf(FlywayException.class)
			.rootCause()
			.hasMessageContaining("Found non-empty schema(s) \"public\" but no schema history table");

		run(url, withoutV5, "--spring.flyway.baseline-on-migrate=true", "--spring.flyway.baseline-version=1");
		assertThat(output.getOut()).contains("Successfully baselined schema with version: 1",
				"Successfully applied 5 migrations to schema \"public\", now at version v4");
		assertThat(jdbc(url).queryForList("select owner_name from account order by id", String.class))
			.containsExactly("park", "kim", "lee");
	}

	@Test
	void clean_은_기본으로_막혀_있다() throws Exception {
		String url = createDatabase("clean12");
		run(url, location("V1__create_account.sql"));

		assertThatThrownBy(() -> run(url, new Class<?>[] { CleanConfig.class }, location("V1__create_account.sql")))
			.hasRootCauseMessage(
					"Unable to execute clean as it has been disabled with the 'flyway.cleanDisabled' property.");
		assertThat(history(url)).hasSize(1);

		// 개발 환경에서만 clean-disabled 를 false 로 바꾸면 스키마를 지우고 처음부터 다시 적용한다.
		run(url, new Class<?>[] { CleanConfig.class }, location("V1__create_account.sql"),
				"--spring.flyway.clean-disabled=false");
		assertThat(history(url)).hasSize(1);
	}

	@Test
	void 두_인스턴스가_함께_시작해도_V5는_한_번만_실행된다(CapturedOutput output) throws Exception {
		String url = createDatabase("multi12");
		run(url, "--spring.flyway.target=4");

		// 한 JVM 에서 두 앱을 같은 순간에 띄우면 로깅 시스템 초기화가 겹쳐 ConcurrentModificationException 이 날 수 있다.
		// 그래서 두 번째 앱은 1.5초 늦게 띄운다. 첫 앱이 V5 를 실행하는 5초 동안 두 번째 앱이 시작하므로 확인할 내용은 같다.
		long begin = System.nanoTime();
		List<Callable<Long>> starts = List.of(() -> finishedAfter(url, begin, 0), () -> finishedAfter(url, begin, 1500));
		List<Long> millis = new ArrayList<>();
		try (var executor = Executors.newFixedThreadPool(2)) {
			for (Future<Long> future : executor.invokeAll(starts)) {
				millis.add(future.get());
			}
		}

		// 두 인스턴스 모두 V5 가 끝날 때까지(첫 앱이 시작하고 5초 뒤까지) 시작을 마치지 못한다.
		assertThat(millis).allMatch((ms) -> ms >= 5000);
		assertThat(jdbc(url).queryForObject("select count(*) from flyway_schema_history where version = '5'", Integer.class))
			.isEqualTo(1);
		assertThat(output.getOut()).contains("Migrating schema \"public\" to version \"5 - slow change\"",
				"Schema \"public\" is up to date. No migration necessary.");
	}

	// delay 만큼 기다린 뒤 앱을 띄우고, begin 부터 앱이 시작을 마칠 때까지 걸린 시간(ms)을 돌려준다.
	static long finishedAfter(String url, long begin, long delay) throws InterruptedException {
		Thread.sleep(delay);
		run(url);
		return (System.nanoTime() - begin) / 1_000_000;
	}

	// 원고의 RepairConfig, CleanConfig 는 확인한 뒤 지우는 임시 설정이라 테스트에만 둔다.
	// @Configuration 을 붙이면 컴포넌트 스캔으로 모든 테스트에 들어가므로, 붙이지 않고 필요한 실행에만 sources 로 넣는다.
	static class RepairConfig {

		@Bean
		FlywayMigrationStrategy repairThenMigrate() {
			return flyway -> {
				flyway.repair();
				flyway.migrate();
			};
		}
	}

	static class CleanConfig {

		@Bean
		FlywayMigrationStrategy cleanThenMigrate() {
			return flyway -> {
				flyway.clean();
				flyway.migrate();
			};
		}
	}
}
