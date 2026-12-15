package com.example.demo.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import javax.sql.DataSource;

import com.zaxxer.hikari.HikariDataSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.transaction.TransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

// PostgreSQL 컨테이너 하나에 기본 DB(shop)와 회계 DB(ledger)를 만들고, 원고의 주문 세 건 실습을 확인한다.
// 두 DB 의 접속 정보는 @DynamicPropertySource 로 spring.datasource 와 app.datasource.ledger 에 넣는다.
@SpringBootTest(properties = "logging.level.org.springframework.jdbc.support.JdbcTransactionManager=debug")
@AutoConfigureMockMvc
@Testcontainers
@ExtendWith(OutputCaptureExtension.class)
class MultiDataSourceTest {

	@Container
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-alpine").withDatabaseName("shop")
		.withUsername("app")
		.withPassword("app");

	@DynamicPropertySource
	static void properties(DynamicPropertyRegistry registry) throws Exception {
		// 원고 "실습 준비" 절의 docker exec 명령과 같은 일을 한다.
		postgres.execInContainer("psql", "-U", "app", "-d", "postgres", "-c", "create database ledger");
		postgres.execInContainer("psql", "-U", "app", "-d", "ledger", "-c",
				"create table journal (id bigserial primary key, order_id bigint not null, amount bigint not null check (amount between 1 and 1000000))");
		registry.add("spring.datasource.url", postgres::getJdbcUrl);
		registry.add("app.datasource.ledger.url", () -> postgres.getJdbcUrl().replace("/shop", "/ledger"));
	}

	@Autowired
	MockMvcTester mvc;

	@Autowired
	JdbcClient jdbcClient;

	@Autowired
	@Qualifier("ledger")
	JdbcClient ledgerJdbcClient;

	@Autowired
	ApplicationContext context;

	@Autowired
	BrokenOrderService brokenOrderService;

	@BeforeEach
	void reset() {
		jdbcClient.sql("truncate purchase_order restart identity").update();
		jdbcClient.sql("update stock set qty = 10 where product_id = 1").update();
		ledgerJdbcClient.sql("truncate journal restart identity").update();
	}

	List<Long> orders() {
		return jdbcClient.sql("select id from purchase_order order by id").query(Long.class).list();
	}

	List<Long> journalOrders() {
		return ledgerJdbcClient.sql("select order_id from journal order by id").query(Long.class).list();
	}

	int stock() {
		return jdbcClient.sql("select qty from stock where product_id = 1").query(Integer.class).single();
	}

	@Test
	void 두_데이터소스가_각자의_DB에_연결된다(CapturedOutput output) {
		// 컨텍스트는 다른 테스트와 함께 쓰므로 시작 로그 대신 DbCheckRunner 를 한 번 더 실행해 로그를 확인한다.
		context.getBean(DbCheckRunner.class).run(null);
		assertThat(output.getOut()).contains("기본 DB=shop, 회계 DB=ledger");
		assertThat(context.getBean("dataSource", HikariDataSource.class).getPoolName()).isEqualTo("shop-pool");
		assertThat(context.getBean("ledgerDataSource", HikariDataSource.class).getPoolName()).isEqualTo("ledger-pool");
		assertThat(context.getBeansOfType(DataSource.class).keySet()).containsExactlyInAnyOrder("dataSource",
				"ledgerDataSource");
		assertThat(context.getBeansOfType(TransactionManager.class).keySet())
			.containsExactlyInAnyOrder("transactionManager", "ledgerTransactionManager");
	}

	@Test
	void 정상_재고_부족_전표_금액_초과_주문(CapturedOutput output) {
		assertThat(mvc.post().uri("/orders?productId=1&qty=3&amount=30000")).hasStatusOk().hasBodyTextEqualTo("1");
		// MockMvc 는 처리되지 않은 예외를 그대로 돌려준다. 실제 서버에서는 500 응답이다.
		assertThat(mvc.post().uri("/orders?productId=1&qty=20&amount=200000")).hasFailed()
			.failure().rootCause().hasMessageContaining("stock_qty_check");
		assertThat(mvc.post().uri("/orders?productId=1&qty=1&amount=2000000")).hasStatusOk().hasBodyTextEqualTo("3");

		assertThat(orders()).containsExactly(1L, 3L);
		assertThat(stock()).isEqualTo(6);
		assertThat(journalOrders()).containsExactly(1L);
		assertThat(output.getOut()).contains("회계 전표 기록 실패 orderId=3 amount=2000000", "journal_amount_check");
	}

	@Test
	void 주문과_전표는_서로_다른_트랜잭션_관리자로_차례로_커밋한다(CapturedOutput output) {
		assertThat(mvc.post().uri("/orders?productId=1&qty=1&amount=10000")).hasStatusOk();

		String out = output.getOut();
		int order = out.indexOf("Creating new transaction with name [com.example.demo.order.OrderService.place]");
		int ledger = out.indexOf(
				"Creating new transaction with name [com.example.demo.order.LedgerService.record]: PROPAGATION_REQUIRED,ISOLATION_DEFAULT; 'ledgerTransactionManager'");
		assertThat(order).isPositive();
		assertThat(ledger).isGreaterThan(order);
	}

	@Test
	void 한_메서드에서_두_DB에_쓰면_기본_DB만_롤백되고_전표는_남는다() {
		assertThat(brokenOrderService.place(1, 3, 30000)).isEqualTo(1);
		assertThatThrownBy(() -> brokenOrderService.place(1, 20, 200000))
			.isInstanceOf(DataIntegrityViolationException.class)
			.hasMessageContaining("stock_qty_check");

		assertThat(orders()).containsExactly(1L);
		assertThat(stock()).isEqualTo(7);
		assertThat(journalOrders()).containsExactly(1L, 2L);
	}

	// 원고 "한쪽 DB만 롤백되는 현상" 절의 첫 OrderService. 최종 코드에서는 고쳤으므로 테스트에만 둔다.
	static class BrokenOrderService {

		private final JdbcClient jdbcClient;

		private final JdbcClient ledgerJdbcClient;

		BrokenOrderService(JdbcClient jdbcClient, JdbcClient ledgerJdbcClient) {
			this.jdbcClient = jdbcClient;
			this.ledgerJdbcClient = ledgerJdbcClient;
		}

		@Transactional
		public long place(long productId, int qty, long amount) {
			long orderId = jdbcClient.sql("insert into purchase_order (product_id, qty, amount) values (?, ?, ?) returning id")
				.params(productId, qty, amount)
				.query(Long.class)
				.single();
			ledgerJdbcClient.sql("insert into journal (order_id, amount) values (?, ?)").params(orderId, amount).update();
			jdbcClient.sql("update stock set qty = qty - ? where product_id = ?").params(qty, productId).update();
			return orderId;
		}
	}

	@TestConfiguration
	static class BrokenConfig {

		@Bean
		BrokenOrderService brokenOrderService(JdbcClient jdbcClient, @Qualifier("ledger") JdbcClient ledgerJdbcClient) {
			return new BrokenOrderService(jdbcClient, ledgerJdbcClient);
		}
	}
}
