package com.example.inner.it;

import static com.example.inner.it.InnerSystems.batch;
import static com.example.inner.it.InnerSystems.db;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

/** 6, 8, 9편 정보계 데이터 전달, 대조, 운영 점검. 시드 데이터의 영업일 20261216, 20261215 를 쓴다. */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class InfoBatchIT {

    /**
     * 거래 항목(TX_COUNT, TX_AMOUNT) 줄 끝의 DIFF. 계좌 항목은 다른 테스트가 계좌를 만들고 거래하므로 보지 않는다.
     */
    private static final Pattern DIFF = Pattern.compile("^TX_\\w+ .* DIFF$", Pattern.MULTILINE);

    @Test
    @Order(1)
    @DisplayName("계좌 파일 추출과 적재: 이름은 가리고 주민등록번호는 넘기지 않으며, 다시 적재해도 건수가 같다")
    void accountFile() throws Exception {
        // 다른 테스트가 만든 계좌도 함께 추출되므로 건수 대신 내용과 재적재 결과를 본다.
        assertThat(batch("account-extract", "20261216")).contains("계좌 추출:");
        List<String> lines = Files.readAllLines(Path.of("work/out/account_20261216.dat"));
        assertThat(lines).contains("D|11000000000005|C000000004|최*섯|D001|CLOSED|0");
        assertThat(String.join("\n", lines)).doesNotContain("000101-");
        batch("account-load", "work/out/account_20261216.dat");
        int rows = lines.size() - 2;
        assertThat(batch("account-load", "work/out/account_20261216.dat")).contains("지운 행 " + rows + ", 넣은 행 " + rows);
    }

    @Test
    @Order(2)
    @DisplayName("트레일러와 데이터 레코드가 다른 파일은 적재하지 않고 적재 이력에 FAILED 를 남기지 않는다")
    void brokenFile() throws Exception {
        batch("tx-extract", "20261216");
        Path ok = Path.of("work/out/tx_20261216.dat");
        List<String> lines = Files.readAllLines(ok);
        Path broken = Path.of("work/out/tx_broken.dat");
        Files.write(broken, lines.subList(0, lines.size() - 2).stream().toList());
        Files.writeString(broken, lines.getLast() + "\n", java.nio.file.StandardOpenOption.APPEND);
        assertThatThrownBy(() -> com.example.inner.info.Main.run(new String[] {"tx-load", broken.toString()}))
                .hasMessageContaining("트레일러와 데이터 레코드가 다릅니다");
        assertThat(batch("tx-load", ok.toString())).contains("넣은 행 6");
    }

    @Test
    @Order(3)
    @DisplayName("DB 직접 적재도 파일 적재와 같은 건수를 넣는다")
    void direct() {
        assertThat(batch("tx-direct", "20261215")).contains("넣은 행 6");
    }

    @Test
    @Order(4)
    @DisplayName("정보계에서 거래 한 건을 지우면 대조가 DIFF 와 빠진 거래 번호를 보여 주고, 재전송 뒤에는 OK 가 된다")
    void reconcile() {
        assertThat(batch("reconcile", "20261216")).contains("TX_COUNT").doesNotContainPattern(DIFF);
        String txNo = db("info", "info123").sql("SELECT MIN(tx_no) FROM dw_tx WHERE biz_dt = '20261216'").query(String.class).single();
        db("info", "info123").sql("DELETE FROM dw_tx WHERE tx_no = ?").param(txNo).update();
        db("info", "info123").sql("UPDATE dw_tx SET amount = amount + 1 WHERE tx_no = (SELECT MAX(tx_no) FROM dw_tx WHERE biz_dt = '20261216')").update();
        String out = batch("reconcile", "20261216");
        assertThat(out).containsPattern(DIFF).contains("원장에만 있는 거래:").contains(txNo);
        assertThat(batch("resend", "20261216")).contains("넣거나 고친 행 2");
        assertThat(batch("reconcile", "20261216")).doesNotContainPattern(DIFF);
    }

    @Test
    @Order(5)
    @DisplayName("정보계 컬럼이 원장보다 작으면 schema-check 가 WARN 을 찍는다")
    void schema() throws Exception {
        assertThat(batch("schema-check")).contains("같음");
        db("core", "core123").sql("ALTER TABLE account MODIFY cust_name VARCHAR2(100)").update();
        try {
            assertThat(batch("schema-check")).contains("CUST_NAME").contains("WARN 정보계가 작음");
        } finally {
            db("core", "core123").sql("ALTER TABLE account MODIFY cust_name VARCHAR2(50)").update();
            // 원장 컬럼을 바꾸면 조회 전용 DB 의 구체화된 뷰를 다시 만들어야 새로 고칠 수 있다(9편).
            InnerSystems.sql("replica/replica123", "91_recreate_account_mv.sql");
        }
    }

    @Test
    @Order(6)
    @DisplayName("정보계 테이블에 주민등록번호 꼴의 값이 들어가면 pii-scan 이 찾는다")
    void pii() {
        assertThat(batch("pii-scan")).contains("주민등록번호 꼴의 값이 없습니다");
        db("info", "info123").sql("UPDATE dw_account SET cust_name = '900101-1234567' WHERE acct_no = '11000000000005'").update();
        try {
            assertThat(batch("pii-scan")).contains("WARN DW_ACCOUNT.CUST_NAME");
        } finally {
            db("info", "info123").sql("UPDATE dw_account SET cust_name = '최*섯' WHERE acct_no = '11000000000005'").update();
        }
    }

    @Test
    @Order(7)
    @DisplayName("lag-check 는 작업별 마지막 실행과 원장과 정보계의 최근 거래 차이를 보여 준다")
    void lag() {
        assertThat(batch("lag-check", "600")).contains("TX_LOAD").contains("원장 최근 거래");
    }
}
