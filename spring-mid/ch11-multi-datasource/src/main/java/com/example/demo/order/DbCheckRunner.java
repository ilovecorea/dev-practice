package com.example.demo.order;

import java.util.Map;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.TransactionManager;

// 시작할 때 두 데이터소스로 DB 이름을 조회하고, 등록된 DataSource 와 TransactionManager 빈 이름을 로그로 남긴다.
// 타입만 적어 주입한 dataSource 는 기본 DB(shop)에, @Qualifier("ledger") 를 붙인 것은 회계 DB(ledger)에 연결되어야 한다.
@Component
class DbCheckRunner implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(DbCheckRunner.class);

	private final DataSource dataSource;

	private final DataSource ledgerDataSource;

	private final ApplicationContext context;

	DbCheckRunner(DataSource dataSource, @Qualifier("ledger") DataSource ledgerDataSource, ApplicationContext context) {
		this.dataSource = dataSource;
		this.ledgerDataSource = ledgerDataSource;
		this.context = context;
	}

	@Override
	public void run(ApplicationArguments args) {
		String main = JdbcClient.create(dataSource).sql("select current_database()").query(String.class).single();
		String ledger = JdbcClient.create(ledgerDataSource).sql("select current_database()").query(String.class).single();
		log.info("기본 DB={}, 회계 DB={}", main, ledger);
		Map<String, DataSource> ds = context.getBeansOfType(DataSource.class);
		Map<String, TransactionManager> tm = context.getBeansOfType(TransactionManager.class);
		log.info("DataSource 빈={}, TransactionManager 빈={}", ds.keySet(), tm.keySet());
	}
}
