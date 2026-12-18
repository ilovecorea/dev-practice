package com.example.inner.it;

import static com.example.inner.it.InnerSystems.CHANNEL;
import static com.example.inner.it.InnerSystems.get;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import tools.jackson.databind.JsonNode;

/** 1편 대내 연계의 구성. 채널계 화면 요청이 MCI를 거쳐 계정계까지 가는지 본다. */
class OverviewIT {

    @Test
    @DisplayName("채널계 계좌 화면은 MCI를 거쳐 계정계의 잔액 조회와 거래 내역 조회 결과를 조립한다")
    void screen() {
        InnerSystems.Response r = get(CHANNEL + "/ib/accounts/11000000000003", "X-User-Id", "C000000003");
        assertThat(r.status()).isEqualTo(200);
        JsonNode screen = r.body().get("screen");
        assertThat(screen.get("acctNo").asString()).isEqualTo("110-000000-00003");
        assertThat(screen.get("owner").asString()).isEqualTo("박세나");
        assertThat(screen.get("balance").asString()).isEqualTo("50,000,000원");
        assertThat(screen.get("recent")).hasSize(3);
    }
}
