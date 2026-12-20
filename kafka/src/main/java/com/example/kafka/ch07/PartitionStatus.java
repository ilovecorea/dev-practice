package com.example.kafka.ch07;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.kafka.common.Node;
import org.apache.kafka.common.TopicPartitionInfo;

// 리더, 복제본, ISR 을 보고 파티션의 상태를 한 낱말로 정한다.
public final class PartitionStatus {

    private PartitionStatus() {
    }

    static String of(TopicPartitionInfo p, int minIsr) {
        if (p.leader() == null || p.leader().isEmpty()) {
            return "리더 없음";                  // 읽기와 쓰기 모두 불가
        }
        if (p.isr().size() < minIsr) {
            return "쓰기 거부";                  // acks=all 쓰기 불가
        }
        if (p.isr().size() < p.replicas().size()) {
            return "복제 부족";                  // 쓸 수 있지만 여유가 줄었다
        }
        return "정상";
    }

    static String describe(TopicPartitionInfo p, int minIsr) {
        String leader = p.leader() == null || p.leader().isEmpty()
                ? "없음" : String.valueOf(p.leader().id());
        return "파티션 " + p.partition() + " 리더=" + leader
                + " 복제본=" + ids(p.replicas()) + " ISR=" + ids(p.isr())
                + " " + of(p, minIsr);
    }

    private static List<Integer> ids(List<Node> nodes) {
        return nodes == null ? Collections.<Integer>emptyList()
                : nodes.stream().map(Node::id).collect(Collectors.toList());
    }
}
