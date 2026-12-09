package com.example.deposit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

/**
 * 이자 지급 프로시저(pay_interest)를 시험한다.
 * 앞 테스트의 변경이 되돌려졌는지 확인하려고 실행 순서를 고정했다.
 */
@Tag("integration")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class InterestPaymentIT extends OracleTestSupport {

    private Connection conn;

    @BeforeAll
    static void createSchema() throws Exception {
        try (Connection c = connect()) {
            dropTables(c, "tx_history", "account_map", "account", "customer");
            // 테이블과 기준 데이터는 클래스에서 한 번만 만든다.
            SqlScript.run(c, "/db/schema.sql", null);
            SqlScript.run(c, "/db/sample.sql", null);
            SqlScript.runBlocks(c, "/db/interest.sql");
        }
    }

    /** 테스트마다 트랜잭션을 열고, 끝나면 되돌려 다음 테스트가 같은 데이터로 시작하게 한다. */
    @BeforeEach
    void begin() throws Exception {
        conn = connect();
        conn.setAutoCommit(false);
    }

    @AfterEach
    void rollback() throws Exception {
        conn.rollback();
        conn.close();
    }

    @Test
    @Order(1)
    void 이자를_지급하면_잔액과_거래내역이_함께_바뀐다() throws Exception {
        call("101-01-000017", 958, "2026년 12월 결산 이자");

        assertThat(query("SELECT balance FROM account WHERE account_no = '101-01-000017'")).isEqualTo(1_520_958);
        assertThat(query("SELECT COUNT(*) FROM tx_history WHERE account_no = '101-01-000017' AND tx_type = 'INT'")).isEqualTo(1);
    }

    @Test
    @Order(2)
    void 앞_테스트의_변경은_되돌려져_있다() throws Exception {
        assertThat(query("SELECT balance FROM account WHERE account_no = '101-01-000017'")).isEqualTo(1_520_000);
        assertThat(query("SELECT COUNT(*) FROM tx_history")).isZero();
    }

    @Test
    @Order(3)
    void 없는_계좌면_오류를_내고_아무것도_바꾸지_않는다() throws Exception {
        // 프로시저가 RAISE_APPLICATION_ERROR(-20002)로 던진 오류는 JDBC 에서 오류 코드 20002 로 받는다.
        assertThatThrownBy(() -> call("999-01-000001", 958, "없는 계좌"))
                .isInstanceOf(SQLException.class)
                .satisfies(e -> System.out.println(e.getMessage().lines().findFirst().orElse("")))
                .extracting(e -> ((SQLException) e).getErrorCode()).isEqualTo(20002);
        assertThat(query("SELECT COUNT(*) FROM tx_history")).isZero();
    }

    @Test
    @Order(4)
    void 빈_문자열은_NULL로_저장된다() throws Exception {
        // Oracle 은 길이가 0인 문자열을 NULL 로 저장한다. 그래서 memo = '' 조건으로는 찾을 수 없다.
        call("101-01-000017", 958, "");
        assertThat(query("SELECT COUNT(*) FROM tx_history WHERE memo IS NULL")).isEqualTo(1);
        assertThat(query("SELECT COUNT(*) FROM tx_history WHERE memo = ''")).isZero();
    }

    /** pay_interest 프로시저를 호출한다. */
    private void call(String accountNo, long amount, String memo) throws SQLException {
        try (CallableStatement cs = conn.prepareCall("{call pay_interest(?, ?, ?)}")) {
            cs.setString(1, accountNo);
            cs.setLong(2, amount);
            cs.setString(3, memo);
            cs.execute();
        }
    }

    /** 숫자 하나를 돌려주는 SQL 을 실행한다. */
    private long query(String sql) throws SQLException {
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getLong(1);
        }
    }
}
