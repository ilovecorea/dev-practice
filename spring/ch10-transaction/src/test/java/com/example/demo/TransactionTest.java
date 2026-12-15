package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

// 10편: 글의 curl 명령(POST /tx/reset 다음 POST /tx/{mode}?fail=true)과 같은 순서로 요청하고 응답을 비교한다.
// 응답은 Map 이라 키 순서가 실행마다 달라질 수 있어, 키 순서는 비교하지 않는다.
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ExtendWith(OutputCaptureExtension.class)
class TransactionTest {

	@Autowired
	MockMvcTester mvc;

	private void runAfterReset(String mode, boolean fail, String expectedJson) {
		assertThat(mvc.post().uri("/tx/reset")).hasStatusOk();
		assertThat(mvc.post().uri("/tx/" + mode).param("fail", String.valueOf(fail)))
			.hasStatusOk()
			.bodyJson().isEqualTo(expectedJson, JsonCompareMode.STRICT);
	}

	@Test
	void 트랜잭션이_없으면_예외가_나도_두_행이_남는다() {
		runAfterReset("none", true, """
				{"result":"IllegalStateException: 감사 기록 뒤 처리 실패","audit":1,"member":1}""");
	}

	@Test
	void Transactional은_언체크_예외에서_두_SQL을_함께_롤백한다(CapturedOutput output) {
		runAfterReset("required", true, """
				{"result":"IllegalStateException: 감사 기록 뒤 처리 실패","audit":0,"member":0}""");
		assertThat(output.getOut())
			.contains("Creating new transaction with name [com.example.demo.MemberService.register]: PROPAGATION_REQUIRED,ISOLATION_DEFAULT")
			.containsPattern("Acquired Connection \\[HikariProxyConnection@\\d+ wrapping org.postgresql.jdbc.PgConnection@\\w+\\] for JDBC transaction")
			.contains("to manual commit")
			.contains("Initiating transaction rollback")
			.contains("Rolling back JDBC transaction on Connection")
			.contains("after transaction");
	}

	@Test
	void 체크_예외는_기본으로_커밋한다() {
		runAfterReset("checked", true, """
				{"result":"AuditException: 감사 기록 확인 실패","audit":1,"member":1}""");
	}

	@Test
	void rollbackFor를_쓰면_체크_예외도_롤백한다() {
		runAfterReset("checked-rollback", true, """
				{"result":"AuditException: 감사 기록 확인 실패","audit":0,"member":0}""");
	}

	@Test
	void 자기_호출은_트랜잭션이_적용되지_않는다() {
		runAfterReset("self", true, """
				{"result":"IllegalStateException: 감사 기록 뒤 처리 실패","audit":1,"member":1}""");
	}

	@Test
	void package_private_메서드에도_트랜잭션이_적용된다() {
		runAfterReset("package", true, """
				{"result":"IllegalStateException: 감사 기록 뒤 처리 실패","audit":0,"member":0}""");
	}

	@Test
	void REQUIRES_NEW로_기록한_감사는_남는다(CapturedOutput output) {
		runAfterReset("requires-new", true, """
				{"result":"IllegalStateException: 감사 기록 뒤 처리 실패","audit":1,"member":0}""");
		assertThat(output.getOut())
			.contains("Creating new transaction with name [com.example.demo.MemberService.registerWithNewAudit]: PROPAGATION_REQUIRED,ISOLATION_DEFAULT")
			.contains("Suspending current transaction, creating new transaction with name [com.example.demo.AuditService.record]")
			.contains("Resuming suspended transaction after completion of inner transaction");
	}

	@Test
	void 격리_수준() {
		assertThat(mvc.get().uri("/tx/isolation"))
			.hasStatusOk()
			.bodyJson().isEqualTo("""
					{"default":"read committed","repeatableRead":"repeatable read"}""", JsonCompareMode.STRICT);
	}

	@Test
	void 읽기_전용_트랜잭션은_insert를_거부한다() {
		assertThat(mvc.post().uri("/tx/reset")).hasStatusOk();
		assertThat(mvc.post().uri("/tx/readonly"))
			.hasStatusOk()
			.bodyJson().extractingPath("$.result").asString()
			.startsWith("UncategorizedSQLException: ")
			.contains("ERROR: cannot execute INSERT in a read-only transaction")
			.contains("SQL state [25006]; error code [0]");
	}
}
