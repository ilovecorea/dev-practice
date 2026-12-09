package com.example.deposit;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** 생성기로 만든 고객 1만 명의 데이터가 건수, 업무 규칙, 재현성을 지키는지 확인한다. */
@Tag("integration")
class GeneratedDataIT extends OracleTestSupport {

    static Connection conn;

    @BeforeAll
    static void load() throws Exception {
        conn = connect();
        dropTables(conn, "tx_history", "account_map", "account", "customer");
        SqlScript.run(conn, "/db/schema.sql", null);
        // seed 를 고정해 실행할 때마다 같은 데이터를 만든다. 생성 시간도 함께 출력한다.
        long start = System.nanoTime();
        new TestDataGenerator(20261209L).generate(conn, 10_000);
        System.out.printf("생성 시간 %d ms%n", (System.nanoTime() - start) / 1_000_000);
    }

    @Test
    void 상품별_건수와_잔액_범위() throws Exception {
        // 상품별 분포를 출력해 눈으로도 확인한다.
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(
                "SELECT product_cd, COUNT(*), MIN(balance), MAX(balance), SUM(CASE WHEN balance = 0 THEN 1 ELSE 0 END) "
                        + "FROM account GROUP BY product_cd ORDER BY product_cd")) {
            System.out.println("상품 건수 최소잔액 최대잔액 잔액0원");
            while (rs.next()) {
                System.out.printf("%s %,d %,d %,d %,d%n", rs.getString(1), rs.getLong(2), rs.getLong(3),
                        rs.getLong(4), rs.getLong(5));
            }
        }
        // 고객 수와, 고객마다 하나씩 갖는 입출금 예금 수가 맞는지 확인한다.
        assertThat(count("SELECT COUNT(*) FROM customer")).isEqualTo(10_000);
        assertThat(count("SELECT COUNT(*) FROM account WHERE product_cd = 'DDA'")).isEqualTo(10_000);
    }

    @Test
    void 업무_규칙을_어긴_데이터가_없다() throws Exception {
        // 주말 개설 계좌
        assertThat(count("SELECT COUNT(*) FROM account WHERE TO_CHAR(open_date, 'DY', 'NLS_DATE_LANGUAGE=ENGLISH') IN ('SAT', 'SUN')")).isZero();
        // 만 19세 미만 고객
        assertThat(count("SELECT COUNT(*) FROM customer WHERE MONTHS_BETWEEN(DATE '2026-12-09', birth_date) < 19 * 12")).isZero();
        // 100만 원 단위가 아닌 정기예금
        assertThat(count("SELECT COUNT(*) FROM account WHERE product_cd = 'TDA' AND MOD(balance, 1000000) <> 0")).isZero();
        // 음수 잔액
        assertThat(count("SELECT COUNT(*) FROM account WHERE balance < 0")).isZero();
    }

    @Test
    void 같은_seed_로_만들면_같은_데이터() throws Exception {
        assertThat(count("SELECT SUM(balance) FROM account")).isEqualTo(sumFor(20261209L));
    }

    /** 지금 데이터를 백업해 두고 같은 seed 로 다시 만든 뒤 잔액 합계를 구한다. 끝나면 원래 데이터로 되돌린다. */
    private long sumFor(long seed) throws Exception {
        try (Statement st = conn.createStatement()) {
            st.execute("CREATE TABLE customer_bak AS SELECT * FROM customer");
            st.execute("CREATE TABLE account_bak AS SELECT * FROM account");
            st.execute("DELETE FROM account");
            st.execute("DELETE FROM customer");
            new TestDataGenerator(seed).generate(conn, 10_000);
            long sum = count("SELECT SUM(balance) FROM account");
            st.execute("DELETE FROM account");
            st.execute("DELETE FROM customer");
            st.execute("INSERT INTO customer SELECT * FROM customer_bak");
            st.execute("INSERT INTO account SELECT * FROM account_bak");
            st.execute("DROP TABLE customer_bak");
            st.execute("DROP TABLE account_bak");
            conn.commit();
            return sum;
        }
    }

    /** 숫자 하나를 돌려주는 SQL 을 실행한다. */
    private long count(String sql) throws Exception {
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getLong(1);
        }
    }
}
