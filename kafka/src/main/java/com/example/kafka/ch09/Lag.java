package com.example.kafka.ch09;

import java.util.Map;
import java.util.TreeMap;
import org.apache.kafka.common.TopicPartition;

// 지연 = 파티션의 끝 오프셋 - 그룹이 커밋한 오프셋
public final class Lag {

    private Lag() {
    }

    // 커밋한 적이 없는 파티션은 -1 로 둔다
    static Map<Integer, Long> byPartition(Map<TopicPartition, Long> end,
                                          Map<TopicPartition, Long> committed) {
        Map<Integer, Long> lag = new TreeMap<>();
        end.forEach((tp, offset) -> {
            Long c = committed.get(tp);
            lag.put(tp.partition(), c == null ? -1 : Math.max(0, offset - c));
        });
        return lag;
    }

    // 두 번 확인한 사이에 지연이 줄었는지로 소비자의 상태를 정한다
    static String trend(long before, long now, int members) {
        if (now == 0) {
            return "정상";
        }
        if (members == 0) {
            return "소비자 없음";
        }
        if (now < before) {
            return "따라잡는 중";
        }
        return now == before ? "변화 없음" : "밀리는 중";
    }
}
