package com.example.kafka.ch05;

import java.time.Duration;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeSet;
import org.apache.kafka.clients.consumer.ConsumerRebalanceListener;
import org.apache.kafka.clients.consumer.CooperativeStickyAssignor;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.consumer.RangeAssignor;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;

// 소비자를 하나씩 늘렸다가 줄이며 파티션 이동을 출력한다.
// 사용법: RebalanceDemo <range|cooperative>
public class RebalanceDemo {
    private static final long START = System.currentTimeMillis();

    public static void main(String[] args) throws Exception {
        String assignor = args[0].equals("range")
            ? RangeAssignor.class.getName() : CooperativeStickyAssignor.class.getName();
        String group = "ch05-" + args[0];
        // A는 0~28초, B는 8~28초, C는 16~22초 동안 그룹에 있다.
        new Thread(() -> run(group, assignor, "A", 0, 28)).start();
        new Thread(() -> run(group, assignor, "B", 8, 28)).start();
        new Thread(() -> run(group, assignor, "C", 16, 22)).start();
    }

    static void run(String group, String assignor, String name, int from, int to) {
        while (elapsed() < from) {
            sleep(50);
        }
        Map<String, Object> props = new HashMap<>();
        props.put("bootstrap.servers", "localhost:9092");
        props.put("group.id", group);
        props.put("client.id", name);
        props.put("partition.assignment.strategy", assignor);
        try (KafkaConsumer<String, String> consumer =
                 new KafkaConsumer<>(props, new StringDeserializer(), new StringDeserializer())) {
            log(name, "시작");
            consumer.subscribe(Collections.singleton("ch05-six"), new LogListener(name));
            while (elapsed() < to) {
                consumer.poll(Duration.ofMillis(100));
            }
            log(name, "종료");
        }
    }

    // 파티션이 들어오고 나갈 때 poll(또는 close)을 호출한 스레드에서 실행된다.
    static class LogListener implements ConsumerRebalanceListener {
        private final String name;

        LogListener(String name) {
            this.name = name;
        }

        @Override
        public void onPartitionsRevoked(Collection<TopicPartition> partitions) {
            log(name, "회수 " + numbers(partitions)); // 처리 중인 일은 여기서 커밋한다.
        }

        @Override
        public void onPartitionsAssigned(Collection<TopicPartition> partitions) {
            log(name, "배정 " + numbers(partitions));
        }
    }

    static String numbers(Collection<TopicPartition> partitions) {
        TreeSet<Integer> set = new TreeSet<>();
        partitions.forEach(tp -> set.add(tp.partition()));
        return set.toString();
    }

    static double elapsed() {
        return (System.currentTimeMillis() - START) / 1000.0;
    }

    static void log(String name, String message) {
        System.out.printf("%5.1f초 %s %s%n", elapsed(), name, message);
    }

    static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }
}
