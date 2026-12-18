package com.example.inner.it;

import static com.example.inner.it.InnerSystems.CHANNEL;
import static com.example.inner.it.InnerSystems.MCI;
import static com.example.inner.it.InnerSystems.account;
import static com.example.inner.it.InnerSystems.balance;
import static com.example.inner.it.InnerSystems.post;
import static com.example.inner.it.InnerSystems.tx;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** 2편 채널계와 계정계의 역할. 형식 검증은 채널계가, 업무 규칙 검증은 계정계가 한다. */
class BoundaryIT {

    @Test
    @DisplayName("채널계는 금액 형식이 틀린 이체를 C001로 거절하고 MCI로 보내지 않는다")
    void channelRejectsFormat() {
        InnerSystems.Response r = post(CHANNEL + "/ib/transfer",
                Map.of("fromAcct", "13000000000001", "toAcct", "13000000000002", "amount", "-100"), "X-User-Id", "IT");
        assertThat(r.status()).isEqualTo(400);
        assertThat(r.body().get("resultCode").asString()).isEqualTo("C001");
    }

    @Test
    @DisplayName("채널계를 거치지 않고 MCI로 보낸 음수 금액도 계정계가 E001로 거절한다")
    void coreRejectsNegative() {
        String from = account("13000000000011", "ACTIVE", 100_000);
        String to = account("13000000000012", "ACTIVE", 0);
        InnerSystems.Response r = post(MCI + "/mci", tx("TRF01", "IB", Map.of("fromAcct", from, "toAcct", to, "amount", -100)));
        assertThat(r.body().get("resultCode").asString()).isEqualTo("E001");
        assertThat(balance(from)).isEqualTo(100_000);
    }

    @Test
    @DisplayName("거래 정지 계좌와 잔액 부족은 계정계가 E102, E103으로 거절하고 원장은 바뀌지 않는다")
    void coreRejectsRules() {
        String suspended = account("13000000000021", "SUSPENDED", 100_000);
        String poor = account("13000000000022", "ACTIVE", 1_000);
        String to = account("13000000000023", "ACTIVE", 0);
        assertThat(post(MCI + "/mci", tx("TRF01", "IB", Map.of("fromAcct", suspended, "toAcct", to, "amount", 10)))
                .body().get("resultCode").asString()).isEqualTo("E102");
        assertThat(post(MCI + "/mci", tx("TRF01", "IB", Map.of("fromAcct", poor, "toAcct", to, "amount", 5_000)))
                .body().get("resultCode").asString()).isEqualTo("E103");
        assertThat(balance(to)).isZero();
    }

    @Test
    @DisplayName("채널계를 거치지 않은 긴 통장 표시도 계정계가 DB 오류 대신 E001로 거절한다")
    void coreChecksMemoLength() {
        String from = account("13000000000031", "ACTIVE", 100_000);
        String to = account("13000000000032", "ACTIVE", 0);
        InnerSystems.Response r = post(MCI + "/mci", tx("TRF01", "IB",
                Map.of("fromAcct", from, "toAcct", to, "amount", 100, "memo", "2026년 12월 동호회 회비와 연말 모임 회비")));
        assertThat(r.body().get("resultCode").asString()).isEqualTo("E001");
        assertThat(balance(from)).isEqualTo(100_000);
    }
}
