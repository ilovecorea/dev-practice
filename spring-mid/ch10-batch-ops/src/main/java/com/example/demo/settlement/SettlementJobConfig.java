package com.example.demo.settlement;

import java.time.LocalDate;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.FlatFileParseException;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

// 9편의 settlementJob 에 10편에서 바꾼 내용을 모두 넣은 최종 설정이다.
//  - faultTolerant(): 잘못된 줄(FlatFileParseException)은 10줄까지 건너뛰고, 일시적인 DB 오류는 2번 더 시도한다.
//  - settle.chunk-size: 청크 크기(기본 100). settle.threads: 처리기를 동시에 실행할 스레드 수(기본 0, 동시 실행 안 함).
//  - 작업 파라미터 failTimes 와 설정 settle.delay-ms 는 재시도와 동시 실행을 시험하려고 처리기에 넣은 값이다.
@Configuration(proxyBeanMethods = false)
public class SettlementJobConfig {

	private static final Logger log = LoggerFactory.getLogger(SettlementJobConfig.class);

	@Bean
	Job settlementJob(JobRepository jobRepository, Step clearStep, Step settleStep) {
		return new JobBuilder("settlementJob", jobRepository)
			.start(clearStep)
			.next(settleStep)
			.build();
	}

	@Bean
	Step clearStep(JobRepository jobRepository, PlatformTransactionManager transactionManager, Tasklet clearTasklet) {
		return new StepBuilder("clearStep", jobRepository)
			.tasklet(clearTasklet, transactionManager)
			.build();
	}

	@Bean
	@StepScope
	Tasklet clearTasklet(JdbcTemplate jdbcTemplate, @Value("#{jobParameters['settleDate']}") LocalDate settleDate) {
		return (contribution, chunkContext) -> {
			int deleted = jdbcTemplate.update("delete from settlement where settle_date = ?", settleDate);
			log.info("정산일 {} 기존 정산 {}건 삭제", settleDate, deleted);
			return RepeatStatus.FINISHED;
		};
	}

	@Bean
	Step settleStep(JobRepository jobRepository, PlatformTransactionManager transactionManager,
			FlatFileItemReader<OrderLine> orderReader, SettlementProcessor settlementProcessor,
			JdbcBatchItemWriter<Settlement> settlementWriter, ThreadPoolTaskExecutor settleTaskExecutor,
			@Value("${settle.chunk-size:100}") int chunkSize, @Value("${settle.threads:0}") int threads) {
		var builder = new StepBuilder("settleStep", jobRepository)
			.<OrderLine, Settlement>chunk(chunkSize)
			.transactionManager(transactionManager)
			.reader(orderReader)
			.processor(settlementProcessor)
			.writer(settlementWriter)
			.faultTolerant()
			.skip(FlatFileParseException.class)
			.skipLimit(10)
			.skipListener(new SkippedLineListener())
			.retry(TransientDataAccessException.class)
			.retryLimit(2);
		if (threads > 0) {
			builder.taskExecutor(settleTaskExecutor);
		}
		return builder.build();
	}

	@Bean
	ThreadPoolTaskExecutor settleTaskExecutor(@Value("${settle.threads:0}") int threads) {
		ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
		executor.setCorePoolSize(Math.max(threads, 1));
		executor.setThreadNamePrefix("settle-");
		return executor;
	}

	@Bean
	@StepScope
	FlatFileItemReader<OrderLine> orderReader(@Value("#{jobParameters['inputFile']}") String inputFile) {
		return new FlatFileItemReaderBuilder<OrderLine>()
			.name("orderReader")
			.resource(new FileSystemResource(inputFile))
			.linesToSkip(1)
			.delimited()
			.names("orderId", "customerId", "amount")
			.targetType(OrderLine.class)
			.build();
	}

	@Bean
	@StepScope
	SettlementProcessor settlementProcessor(@Value("#{jobParameters['settleDate']}") LocalDate settleDate,
			@Value("#{jobParameters['failTimes'] ?: 0}") int failTimes, @Value("${settle.delay-ms:0}") long delayMs) {
		return new SettlementProcessor(settleDate, failTimes, delayMs);
	}

	@Bean
	JdbcBatchItemWriter<Settlement> settlementWriter(DataSource dataSource) {
		return new JdbcBatchItemWriterBuilder<Settlement>()
			.dataSource(dataSource)
			.sql("insert into settlement (order_id, customer_id, amount, fee, settle_date) "
					+ "values (:orderId, :customerId, :amount, :fee, :settleDate)")
			.beanMapped()
			.build();
	}
}
