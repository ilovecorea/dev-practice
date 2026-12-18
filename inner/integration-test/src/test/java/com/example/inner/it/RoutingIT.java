package com.example.inner.it;

import static com.example.inner.it.InnerSystems.MCI;
import static com.example.inner.it.InnerSystems.post;
import static com.example.inner.it.InnerSystems.tx;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** 3편 거래 요청 흐름. MCI는 공통 헤더만 보고 거래를 보낼 곳을 정한다. */
class RoutingIT {

    @Test
    @DisplayName("거래 코드 BAL01은 계정계로 가서 정상 응답한다")
    void routesToCore() {
        assertThat(post(MCI + "/mci", tx("BAL01", "MB", Map.of("acctNo", "11000000000002")))
                .body().get("resultCode").asString()).isEqualTo("0000");
    }

    @Test
    @DisplayName("등록되지 않은 채널 구분 코드는 M001, 등록되지 않은 거래 코드는 M002로 MCI가 거절한다")
    void rejectsHeader() {
        assertThat(post(MCI + "/mci", tx("BAL01", "XX", Map.of("acctNo", "11000000000002")))
                .body().get("resultCode").asString()).isEqualTo("M001");
        assertThat(post(MCI + "/mci", tx("ZZZ01", "IB", Map.of()))
                .body().get("resultCode").asString()).isEqualTo("M002");
    }

    @Test
    @DisplayName("대상 시스템이 떠 있지 않으면 MCI가 M003으로 응답한다")
    void targetDown() {
        assertThat(post(MCI + "/mci", tx("LON01", "IB", Map.of()))
                .body().get("resultCode").asString()).isEqualTo("M003");
    }

    @Test
    @DisplayName("계정계가 3초 안에 응답하지 않으면 MCI는 M004로 응답하지만, 계정계는 거래를 끝까지 처리한다")
    void readTimeout() throws Exception {
        String from = InnerSystems.account("16000000000001", "ACTIVE", 100_000);
        String to = InnerSystems.account("16000000000002", "ACTIVE", 0);
        try (java.sql.Connection lock = InnerSystems.connect("core", "core123")) {
            lock.setAutoCommit(false);
            lock.createStatement().executeQuery("SELECT * FROM account WHERE acct_no = '" + from + "' FOR UPDATE").close();
            assertThat(post(MCI + "/mci", tx("TRF01", "MB", Map.of("fromAcct", from, "toAcct", to, "amount", 30_000)))
                    .body().get("resultCode").asString()).isEqualTo("M004");
            lock.rollback();
        }
        Thread.sleep(1000);
        assertThat(InnerSystems.balance(from)).isEqualTo(70_000);
    }
}
