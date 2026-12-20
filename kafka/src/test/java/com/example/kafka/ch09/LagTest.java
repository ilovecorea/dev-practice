package com.example.kafka.ch09;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashMap;
import java.util.Map;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.Test;

class LagTest {

    @Test
    void 끝_오프셋에서_커밋한_오프셋을_뺀다() {
        Map<TopicPartition, Long> end = new HashMap<>();
        end.put(new TopicPartition("t", 0), 100L);
        end.put(new TopicPartition("t", 1), 50L);
        Map<TopicPartition, Long> committed = new HashMap<>();
        committed.put(new TopicPartition("t", 0), 70L);

        Map<Integer, Long> lag = Lag.byPartition(end, committed);

        assertEquals(30L, lag.get(0));
        assertEquals(-1L, lag.get(1));          // 커밋한 적이 없다
    }

    @Test
    void 지연의_변화와_소비자_수로_상태를_정한다() {
        assertEquals("정상", Lag.trend(10, 0, 1));
        assertEquals("소비자 없음", Lag.trend(10, 20, 0));
        assertEquals("밀리는 중", Lag.trend(10, 20, 1));
        assertEquals("따라잡는 중", Lag.trend(20, 10, 1));
    }

    @Test
    void 디스크_사용률을_계산한다() {
        assertEquals(75, DiskCheck.usedPercent(400, 100));
        assertEquals(-1, DiskCheck.usedPercent(-1, -1));
    }
}
