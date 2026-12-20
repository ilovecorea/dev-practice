package com.example.kafka.ch07;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.apache.kafka.common.Node;
import org.apache.kafka.common.TopicPartitionInfo;
import org.junit.jupiter.api.Test;

class PartitionStatusTest {

    @Test
    void ISR_수에_따라_상태를_정한다() {
        assertEquals("정상", PartitionStatus.of(partition(1, 1, 2, 3), 2));
        assertEquals("복제 부족", PartitionStatus.of(partition(2, 2, 3), 2));
        assertEquals("쓰기 거부", PartitionStatus.of(partition(3, 3), 2));
        assertEquals("리더 없음", PartitionStatus.of(partition(null, 3), 2));
    }

    @Test
    void 리더와_ISR을_한_줄로_보여_준다() {
        assertEquals("파티션 0 리더=2 복제본=[1, 2, 3] ISR=[2, 3] 복제 부족",
                PartitionStatus.describe(partition(2, 2, 3), 2));
    }

    private static TopicPartitionInfo partition(Integer leader, int... isr) {
        return new TopicPartitionInfo(0, leader == null ? null : node(leader),
                nodes(1, 2, 3), nodes(isr));
    }

    private static List<Node> nodes(int... ids) {
        List<Node> nodes = new ArrayList<>();
        for (int id : ids) {
            nodes.add(node(id));
        }
        return nodes;
    }

    private static Node node(int id) {
        return new Node(id, "localhost", 29091 + id);
    }
}
