package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ConfigurableApplicationContext;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

// 8편 "테이블 생성", "ID 생성과 시퀀스", "open-in-view 설정"
// 애플리케이션을 끄고 다시 켜는 실습이라, 컨테이너를 직접 띄우고 SpringApplication 을 여러 번 실행한다.
// 실습마다 빈 데이터베이스를 새로 만들어 쓴다.
@ExtendWith(OutputCaptureExtension.class)
class SchemaAndSequenceTest {

	static final PostgreSQLContainer postgres = new PostgreSQLContainer(DockerImageName.parse("postgres:18-alpine"));

	@BeforeAll
	static void start() {
		postgres.start();
	}

	@AfterAll
	static void stop() {
		postgres.stop();
	}

	static String createDatabase(String name) throws Exception {
		try (Connection c = DriverManager.getConnection(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
				Statement s = c.createStatement()) {
			s.execute("create database " + name);
		}
		return postgres.getJdbcUrl().replace("/" + postgres.getDatabaseName(), "/" + name);
	}

	static ConfigurableApplicationContext run(String url, String... args) {
		List<String> all = new ArrayList<>(List.of("--spring.datasource.url=" + url,
				"--spring.datasource.username=" + postgres.getUsername(),
				"--spring.datasource.password=" + postgres.getPassword()));
		all.addAll(List.of(args));
		SpringApplication app = new SpringApplication(DemoApplication.class);
		app.setWebApplicationType(WebApplicationType.NONE);
		return app.run(all.toArray(String[]::new));
	}

	@Test
	void ddl_auto_기본값_none이면_테이블이_없어_저장에_실패한다(CapturedOutput output) throws Exception {
		String url = createDatabase("no_table");
		try (ConfigurableApplicationContext context = run(url)) {
			MemberRepository repository = context.getBean(MemberRepository.class);
			assertThatThrownBy(() -> repository.save(new Member("홍길동", "hong@example.com", 30)))
				.isInstanceOf(Exception.class);
		}
		// 글에는 relation "member" does not exist 가 적혀 있다. 이 코드로 실행하면 insert 앞의
		// select nextval('member_seq') 가 먼저 실패해 member_seq 가 없다는 오류가 나온다.
		assertThat(output).contains("ERROR: relation \"member_seq\" does not exist");
	}

	@Test
	void validate는_테이블이_없으면_시작에_실패한다() throws Exception {
		String url = createDatabase("validate_db");
		assertThatThrownBy(() -> run(url, "--spring.jpa.hibernate.ddl-auto=validate"))
			.rootCause().hasMessageContaining("Schema validation: missing table [member]");
	}

	@Test
	void create는_시퀀스와_테이블을_만든다(CapturedOutput output) throws Exception {
		String url = createDatabase("create_db");
		try (ConfigurableApplicationContext context = run(url, "--spring.jpa.hibernate.ddl-auto=create",
				"--spring.jpa.show-sql=true")) {
			assertThat(output.getOut())
				.contains("Hibernate: drop table if exists member cascade")
				.contains("Hibernate: drop sequence if exists member_seq")
				.contains("Hibernate: create sequence member_seq start with 1 increment by 50")
				.contains("Hibernate: create table member (age integer not null, id bigint not null, name varchar(50) not null, email varchar(255) not null unique, primary key (id))");
		}
	}

	@Test
	void 다시_시작하면_id가_52부터_시작한다() throws Exception {
		String url = createDatabase("sequence_db");
		try (ConfigurableApplicationContext context = run(url, "--spring.jpa.hibernate.ddl-auto=create")) {
			MemberRepository repository = context.getBean(MemberRepository.class);
			repository.save(new Member("홍길동", "hong@example.com", 30));
			repository.save(new Member("김철수", "kim@example.com", 25));
			assertThat(repository.save(new Member("이영희", "lee@example.com", 41)).getId()).isEqualTo(3L);
		}
		// 앱을 다시 시작하면 메모리에 받아 둔 번호(4~51)는 버려진다.
		try (ConfigurableApplicationContext context = run(url)) {
			Member park = context.getBean(MemberRepository.class).save(new Member("박민수", "park@example.com", 35));
			assertThat(park.getId()).isEqualTo(52L);
		}
		try (Connection c = DriverManager.getConnection(url, postgres.getUsername(), postgres.getPassword());
				Statement s = c.createStatement();
				ResultSet rs = s.executeQuery(
						"select last_value, increment_by from pg_sequences where sequencename='member_seq'")) {
			rs.next();
			assertThat(rs.getLong("last_value")).isEqualTo(101L);
			assertThat(rs.getLong("increment_by")).isEqualTo(50L);
		}
	}

	@Test
	void open_in_view를_정하지_않으면_경고가_나온다(CapturedOutput output) throws Exception {
		String url = createDatabase("osiv_db");
		// 웹 애플리케이션일 때만 경고가 나오므로 서블릿 웹 서버를 무작위 포트로 띄운다.
		// application.yml 대신 open-in-view 가 없는 설정 파일을 읽는다.
		SpringApplication app = new SpringApplication(DemoApplication.class);
		try (ConfigurableApplicationContext context = app.run("--server.port=0",
				"--spring.config.location=classpath:/no-osiv.yml",
				"--spring.datasource.url=" + url,
				"--spring.datasource.username=" + postgres.getUsername(),
				"--spring.datasource.password=" + postgres.getPassword())) {
			assertThat(output).contains(
					"spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning");
		}
	}

	@Test
	void open_in_view를_false로_두면_경고가_없다(CapturedOutput output) throws Exception {
		String url = createDatabase("osiv_off_db");
		SpringApplication app = new SpringApplication(DemoApplication.class);
		try (ConfigurableApplicationContext context = app.run("--server.port=0",
				"--spring.datasource.url=" + url,
				"--spring.datasource.username=" + postgres.getUsername(),
				"--spring.datasource.password=" + postgres.getPassword())) {
			assertThat(output).doesNotContain("spring.jpa.open-in-view is enabled by default");
		}
	}
}
