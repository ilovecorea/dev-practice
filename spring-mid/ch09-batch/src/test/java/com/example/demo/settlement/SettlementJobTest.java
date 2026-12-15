package com.example.demo.settlement;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.test.JobOperatorTestUtils;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(properties = "spring.batch.job.enabled=false")
@SpringBatchTest
@Testcontainers
class SettlementJobTest {

	@Container
	@ServiceConnection
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-alpine");

	@Autowired
	JobOperatorTestUtils jobOperatorTestUtils;

	@Autowired
	JdbcTemplate jdbcTemplate;

	@Test
	void 주문_파일을_읽어_정산을_저장한다() throws Exception {
		JobParameters parameters = new JobParametersBuilder()
			.addLocalDate("settleDate", LocalDate.of(2026, 12, 14))
			.addString("inputFile", "data/orders-20261214.csv")
			.toJobParameters();

		JobExecution execution = jobOperatorTestUtils.startJob(parameters);

		assertThat(execution.getStatus()).isEqualTo(BatchStatus.COMPLETED);
		Integer count = jdbcTemplate.queryForObject("select count(*) from settlement", Integer.class);
		assertThat(count).isEqualTo(996);
	}
}
