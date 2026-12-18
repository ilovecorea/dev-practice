package com.example.inner.it;

import static com.example.inner.it.InnerSystems.MCI;
import static com.example.inner.it.InnerSystems.account;
import static com.example.inner.it.InnerSystems.db;
import static com.example.inner.it.InnerSystems.post;
import static com.example.inner.it.InnerSystems.tx;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;

/** 4편 채널별 거래 통제. 계정계 시각은 10:00 으로 고정되어 있다. */
@ResourceLock("channel_ctrl")
class ChannelControlIT {

    private static String code(String channel, String from, String to, long amount) {
        return post(MCI + "/mci", tx("TRF01", channel, Map.of("fromAcct", from, "toAcct", to, "amount", amount)))
                .body().get("resultCode").asString();
    }

    @Test
    @DisplayName("모바일뱅킹 1회 한도 5,000,000원을 넘으면 E202, 콜센터 1일 한도 3,000,000원을 넘으면 E203")
    void limits() {
        String from = account("14000000000001", "ACTIVE", 100_000_000);
        String to = account("14000000000002", "ACTIVE", 0);
        assertThat(code("MB", from, to, 5_000_001)).isEqualTo("E202");
        assertThat(code("CC", from, to, 1_000_000)).isEqualTo("0000");
        assertThat(code("CC", from, to, 1_000_000)).isEqualTo("0000");
        assertThat(code("CC", from, to, 1_000_000)).isEqualTo("0000");
        assertThat(code("CC", from, to, 1)).isEqualTo("E203");
        // 같은 계좌라도 채널이 다르면 그 채널의 한도를 따로 센다.
        assertThat(code("IB", from, to, 1_000_000)).isEqualTo("0000");
    }

    @Test
    @DisplayName("통제 테이블의 영업점 시작 시각을 11:00으로 바꾸면 배포 없이 E201로 거절한다")
    void hours() {
        String from = account("14000000000011", "ACTIVE", 1_000_000);
        String to = account("14000000000012", "ACTIVE", 0);
        assertThat(code("BR", from, to, 1_000)).isEqualTo("0000");
        db("core", "core123").sql("UPDATE channel_ctrl SET open_time = '1100' WHERE channel = 'BR'").update();
        try {
            assertThat(code("BR", from, to, 1_000)).isEqualTo("E201");
        } finally {
            db("core", "core123").sql("UPDATE channel_ctrl SET open_time = '0900' WHERE channel = 'BR'").update();
        }
    }

    @Test
    @DisplayName("마감 작업 중에는 이체를 E204로 거절하고, 잔액 조회는 그대로 처리한다")
    void closing() {
        String from = account("14000000000021", "ACTIVE", 1_000_000);
        String to = account("14000000000022", "ACTIVE", 0);
        db("core", "core123").sql("UPDATE online_status SET status = 'CLOSING'").update();
        try {
            assertThat(code("IB", from, to, 1_000)).isEqualTo("E204");
            assertThat(post(MCI + "/mci", tx("BAL01", "IB", Map.of("acctNo", from))).body().get("resultCode").asString())
                    .isEqualTo("0000");
        } finally {
            db("core", "core123").sql("UPDATE online_status SET status = 'OPEN'").update();
        }
    }
}
