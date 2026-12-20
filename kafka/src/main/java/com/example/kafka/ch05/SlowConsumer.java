package com.example.kafka.ch05;

import java.time.Duration;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.apache.kafka.clients.consumer.CommitFailedException;
import org.apache.kafka.clients.consumer.ConsumerRebalanceListener;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;

// 한 건에 1초씩 걸리는 소비자. 사용법: SlowConsumer <max.poll.records>
public class SlowConsumer {
    public static void main(String[] args) throws Exception {
        Map<String, Object> props = new HashMap<>();
        props.put("bootstrap.servers", "localhost:9092");
        props.put("group.id", "ch05-slow-" + args[0]);
        props.put("client.id", "slow");
        props.put("auto.offset.reset", "earliest");
        props.put("enable.auto.commit", "false");
        props.put("max.poll.records", args[0]);
        props.put("max.poll.interval.ms", "6000"); // 기본값 5분을 6초로 줄여 빨리 재현한다.
        props.put("session.timeout.ms", "6000");

        try (KafkaConsumer<String, String> consumer =
                 new KafkaConsumer<>(props, new StringDeserializer(), new StringDeserializer())) {
            consumer.subscribe(Collections.singleton("ch05-slow"), new LostListener());
            long end = System.currentTimeMillis() + 25_000;
            while (System.currentTimeMillis() < end) {
                ConsumerRecords<String, String> records = consumer.poll(Duration.ofSeconds(1));
                if (records.isEmpty()) {
                    continue;
                }
                StringBuilder keys = new StringBuilder();
                for (ConsumerRecord<String, String> r : records) {
                    Thread.sleep(1000); // 오래 걸리는 처리
                    keys.append(' ').append(r.key());
                }
                System.out.println("처리:" + keys);
                try {
                    consumer.commitSync();
                    System.out.println("커밋 성공");
                } catch (CommitFailedException e) {
                    System.out.println("커밋 실패: " + e);
                }
            }
        }
    }

    static class LostListener implements ConsumerRebalanceListener {
        @Override
        public void onPartitionsAssigned(Collection<TopicPartition> partitions) {
            System.out.println("배정 " + partitions);
        }

        @Override
        public void onPartitionsRevoked(Collection<TopicPartition> partitions) {
            System.out.println("회수 " + partitions);
        }

        @Override
        public void onPartitionsLost(Collection<TopicPartition> partitions) {
            System.out.println("상실 " + partitions); // 이미 다른 소비자가 맡았을 수 있다.
        }
    }
}
