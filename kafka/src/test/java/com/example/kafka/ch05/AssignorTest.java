package com.example.kafka.ch05;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.apache.kafka.clients.consumer.ConsumerPartitionAssignor.Subscription;
import org.apache.kafka.clients.consumer.CooperativeStickyAssignor;
import org.apache.kafka.clients.consumer.RangeAssignor;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.Test;

// 브로커 없이 할당자가 계산한 결과만 확인한다.
class AssignorTest {
    private static final List<String> TOPICS = Collections.singletonList("t");

    @Test
    void 소비자가_파티션보다_많으면_하나는_비어_있다() {
        Map<String, Subscription> members = new HashMap<>();
        for (String name : Arrays.asList("A", "B", "C")) {
            members.put(name, new Subscription(TOPICS));
        }
        Map<String, List<TopicPartition>> result =
            new RangeAssignor().assign(Collections.singletonMap("t", 2), members);
        assertEquals(1, result.get("A").size());
        assertEquals(1, result.get("B").size());
        assertTrue(result.get("C").isEmpty());
    }

    @Test
    void cooperative는_옮길_파티션을_먼저_회수만_한다() {
        List<TopicPartition> owned = Arrays.asList(new TopicPartition("t", 0),
            new TopicPartition("t", 1), new TopicPartition("t", 2), new TopicPartition("t", 3));
        Map<String, Subscription> members = new HashMap<>();
        members.put("A", new Subscription(TOPICS, null, owned, 1, Optional.empty()));
        members.put("B", new Subscription(TOPICS));
        Map<String, List<TopicPartition>> result =
            new CooperativeStickyAssignor().assign(Collections.singletonMap("t", 4), members);
        assertEquals(2, result.get("A").size());
        assertTrue(result.get("B").isEmpty()); // 다음 리밸런싱에서 받는다.
    }
}
