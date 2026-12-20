package com.example.kafka.ch06;

import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;

// 토픽을 처음부터 읽어 오프셋과 함께 출력한다.
// 사용법: Reader <토픽> <read_committed|read_uncommitted>
public class Reader {
    public static void main(String[] args) {
        TopicPartition tp = new TopicPartition(args[0], 0);
        Map<String, Object> props = new HashMap<>();
        props.put("bootstrap.servers", "localhost:9092");
        props.put("isolation.level", args[1]);
        try (KafkaConsumer<String, String> consumer =
                 new KafkaConsumer<>(props, new StringDeserializer(), new StringDeserializer())) {
            consumer.assign(Collections.singleton(tp)); // 그룹 없이 파티션을 직접 고른다.
            consumer.seekToBeginning(Collections.singleton(tp));
            int count = 0;
            for (int i = 0; i < 4; i++) {
                for (ConsumerRecord<String, String> r : consumer.poll(Duration.ofMillis(500))) {
                    System.out.println("offset=" + r.offset() + " " + r.key() + " " + r.value());
                    count++;
                }
            }
            // read_committed면 읽을 수 있는 끝(LSO), read_uncommitted면 로그의 끝이다.
            long end = consumer.endOffsets(Collections.singleton(tp)).get(tp);
            System.out.println(args[1] + ": " + count + "건, 끝 오프셋 " + end);
        }
    }
}
