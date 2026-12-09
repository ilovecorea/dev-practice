package com.example.deposit;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** 가명 처리 SQL(mask.sql)을 실행한 뒤 원래 값이 남지 않았는지, 건수와 합계가 그대로인지 확인한다. */
@Tag("integration")
class MaskingIT extends OracleTestSupport {

    // 실습용 키. 실제 사업에서는 키를 코드에 두지 않고 따로 보관한다.
    private static final String MASK_KEY = "practice-only-key";

    private Connection conn;

    @BeforeEach
    void setUp() throws Exception {
        conn = connect();
        dropTables(conn, "tx_history", "account_map", "account", "customer");
        SqlScript.run(conn, "/db/schema.sql", null);
        SqlScript.run(conn, "/db/sample.sql", null);
    }

    @Test
    void 가명처리_후_원래_값이_남지_않는다() throws Exception {
        print("가명 처리 전");
        SqlScript.run(conn, "/db/mask.sql", MASK_KEY);
        print("가명 처리 후");

        // 기준 데이터(sample.sql)에 넣은 이름과 계좌번호가 하나도 남지 않아야 한다.
        assertThat(count("SELECT COUNT(*) FROM customer WHERE name IN ('김민수', '이서연', '박지훈')")).isZero();
        assertThat(count("SELECT COUNT(*) FROM account WHERE account_no IN "
                + "('101-01-000017', '101-02-000025', '101-01-000033', '205-01-000041')")).isZero();
    }

    @Test
    void 가명처리_후_건수와_잔액_합계가_같다() throws Exception {
        long rows = count("SELECT COUNT(*) FROM account");
        long sum = count("SELECT SUM(balance) FROM account");
        SqlScript.run(conn, "/db/mask.sql", MASK_KEY);
        // 가명 처리는 식별 정보만 바꾼다. 건수, 잔액 합계, 고객과 계좌의 연결은 그대로여야 한다.
        assertThat(count("SELECT COUNT(*) FROM account")).isEqualTo(rows);
        assertThat(count("SELECT SUM(balance) FROM account")).isEqualTo(sum);
        assertThat(count("SELECT COUNT(*) FROM account a WHERE NOT EXISTS "
                + "(SELECT 1 FROM customer c WHERE c.cust_id = a.cust_id)")).isZero();
    }

    /** 숫자 하나를 돌려주는 SQL 을 실행한다. */
    private long count(String sql) throws Exception {
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getLong(1);
        }
    }

    /** 고객과 계좌를 출력해 가명 처리 전후를 눈으로 비교한다. */
    private void print(String title) throws Exception {
        System.out.println("[" + title + "]");
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(
                "SELECT c.cust_id, c.name, TO_CHAR(c.birth_date, 'YYYY-MM-DD'), c.phone, a.account_no, a.balance "
                        + "FROM customer c JOIN account a ON a.cust_id = c.cust_id ORDER BY a.open_date")) {
            while (rs.next()) {
                System.out.printf("%d %s %s %s %s %,d%n", rs.getInt(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getString(5), rs.getLong(6));
            }
        }
    }
}
