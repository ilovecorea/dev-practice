package com.example.inner.it;

import static com.example.inner.it.InnerSystems.batch;
import static com.example.inner.it.InnerSystems.connect;
import static com.example.inner.it.InnerSystems.db;
import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.Statement;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** 7편 변경 데이터 캡처. 늦게 커밋한 트랜잭션과 삭제를 두 방식이 어떻게 다루는지 본다. */
class CdcIT {

    private static long infoCount(String txNo) {
        return db("info", "info123").sql("SELECT COUNT(*) FROM dw_tx WHERE tx_no = ?").param(txNo).query(Long.class).single();
    }

    @Test
    @DisplayName("변경 시각 방식은 기준점보다 늦게 커밋된 행을 놓치고, 리두 로그 방식은 반영한다")
    void lateCommit() throws Exception {
        InnerSystems.account("17000000000001", "ACTIVE", 0);
        batch("ts-cdc");
        batch("log-cdc");
        try (Connection c = connect("core", "core123"); Statement st = c.createStatement()) {
            c.setAutoCommit(false);
            st.executeUpdate("""
                    INSERT INTO tx_hist (tx_no, acct_no, biz_dt, tx_type, amount, balance_after, channel, guid)
                    VALUES ('20261217LATE00000101', '17000000000001', '20261217', 'DEP', 777, 0, 'BR', 'IT-LATE')""");
            // 입금 거래이므로 잔액도 함께 바꾼다. 그래야 8편 대조의 기준일 잔액이 맞는다.
            st.executeUpdate("UPDATE account SET balance = balance + 777 WHERE acct_no = '17000000000001'");
            Thread.sleep(1500);
            // 커밋 전에 두 방식을 실행한다. 변경 시각 방식은 기준점을 지금으로 옮기고, 리두 로그 방식은 진행 중인 트랜잭션 앞에 멈춘다.
            batch("ts-cdc");
            assertThat(batch("log-cdc")).contains("진행 중인 트랜잭션의 시작 SCN");
            c.commit();
        }
        batch("ts-cdc");
        batch("log-cdc");
        assertThat(infoCount("20261217LATE00000101")).isEqualTo(1);
        db("info", "info123").sql("DELETE FROM dw_tx WHERE tx_no = '20261217LATE00000101'").update();
        // 리두 로그 방식으로만 반영된 것을 확인하려고 지운 뒤, 변경 시각 방식만 다시 돌려도 돌아오지 않는다.
        batch("ts-cdc");
        assertThat(infoCount("20261217LATE00000101")).isZero();
    }

    @Test
    @DisplayName("원장에서 지운 거래는 리두 로그 방식만 정보계에서도 지운다")
    void delete() throws Exception {
        InnerSystems.account("17000000000002", "ACTIVE", 0);
        batch("log-cdc");
        db("core", "core123").sql("""
                INSERT INTO tx_hist (tx_no, acct_no, biz_dt, tx_type, amount, balance_after, channel, guid)
                VALUES ('20261217DEL000000101', '17000000000002', '20261217', 'DEP', 1, 0, 'BR', 'IT-DEL')""").update();
        batch("log-cdc");
        assertThat(infoCount("20261217DEL000000101")).isEqualTo(1);
        db("core", "core123").sql("DELETE FROM tx_hist WHERE tx_no = '20261217DEL000000101'").update();
        assertThat(batch("log-cdc")).contains("DELETE");
        assertThat(infoCount("20261217DEL000000101")).isZero();
    }
}
