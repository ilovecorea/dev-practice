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
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;

// settlementJob 은 정산일의 기존 데이터를 지우는 clearStep 과, 100건씩 읽고 처리하고 쓰는 settleStep 을 차례로 실행한다.
// 작업 파라미터는 settleDate(java.time.LocalDate)와 inputFile(문자열) 두 개다.
// 원고 "실행 번호와 incrementer" 절의 RunIdIncrementer 는 넘긴 파라미터를 무시하게 만드는 예로 보여 준 것이라 넣지 않았다.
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
			JdbcBatchItemWriter<Settlement> settlementWriter) {
		return new StepBuilder("settleStep", jobRepository)
			.<OrderLine, Settlement>chunk(100)
			.transactionManager(transactionManager)
			.reader(orderReader)
			.processor(settlementProcessor)
			.writer(settlementWriter)
			.build();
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
	SettlementProcessor settlementProcessor(@Value("#{jobParameters['settleDate']}") LocalDate settleDate) {
		return new SettlementProcessor(settleDate);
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
