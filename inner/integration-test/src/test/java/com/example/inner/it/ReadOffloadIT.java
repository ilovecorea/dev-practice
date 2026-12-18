package com.example.inner.it;

import static com.example.inner.it.InnerSystems.CORE;
import static com.example.inner.it.InnerSystems.CORE_CACHE;
import static com.example.inner.it.InnerSystems.CORE_REPLICA;
import static com.example.inner.it.InnerSystems.account;
import static com.example.inner.it.InnerSystems.db;
import static com.example.inner.it.InnerSystems.post;
import static com.example.inner.it.InnerSystems.tx;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import tools.jackson.databind.JsonNode;

/** 5편 조회 부하 분리. 조회 전용 DB와 캐시는 원장보다 늦은 값을 돌려줄 수 있다. */
class ReadOffloadIT {

    private static JsonNode balance(String base, String acct, boolean fresh) {
        return post(base + "/tx", tx("BAL01", "IB", Map.of("acctNo", acct, "fresh", fresh))).body().get("body");
    }

    private static void transfer(String base, String from, String to, long amount) {
        assertThat(post(base + "/tx", tx("TRF01", "IB", Map.of("fromAcct", from, "toAcct", to, "amount", amount)))
                .body().get("resultCode").asString()).isEqualTo("0000");
    }

    @Test
    @DisplayName("조회 전용 DB는 새로 고치기 전까지 이체 전 잔액을 돌려주고, fresh=true 면 원장을 읽는다")
    void replicaLag() {
        String from = account("15000000000001", "ACTIVE", 1_000_000);
        String to = account("15000000000002", "ACTIVE", 0);
        db("replica", "replica123").sql("BEGIN dbms_mview.refresh('ACCOUNT_MV', 'C'); END;").update();
        transfer(CORE, from, to, 300_000);
        JsonNode stale = balance(CORE_REPLICA, from, false);
        assertThat(stale.get("readFrom").asString()).isEqualTo("replica");
        assertThat(stale.get("balance").asLong()).isEqualTo(1_000_000);
        assertThat(balance(CORE_REPLICA, from, true).get("balance").asLong()).isEqualTo(700_000);
        db("replica", "replica123").sql("BEGIN dbms_mview.refresh('ACCOUNT_MV', 'C'); END;").update();
        assertThat(balance(CORE_REPLICA, from, false).get("balance").asLong()).isEqualTo(700_000);
    }

    @Test
    @DisplayName("이체 뒤 캐시를 지우지 않으면 캐시가 이체 전 잔액을 돌려준다")
    void staleCache() {
        String from = account("15000000000011", "ACTIVE", 500_000);
        String to = account("15000000000012", "ACTIVE", 0);
        assertThat(balance(CORE_CACHE, from, false).get("readFrom").asString()).isEqualTo("primary");
        transfer(CORE_CACHE, from, to, 100_000);
        JsonNode cached = balance(CORE_CACHE, from, false);
        assertThat(cached.get("readFrom").asString()).isEqualTo("cache");
        assertThat(cached.get("balance").asLong()).isEqualTo(500_000);
        assertThat(balance(CORE_CACHE, from, true).get("balance").asLong()).isEqualTo(400_000);
    }
}
