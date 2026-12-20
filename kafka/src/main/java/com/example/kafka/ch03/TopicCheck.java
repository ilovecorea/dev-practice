package com.example.kafka.ch03;

import java.time.Duration;
import java.util.Collections;
import java.util.Properties;
import java.util.TreeMap;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;

// 토픽에 저장된 번호를 읽어 빠진 번호와 중복된 번호를 센다. 인자: 토픽, 보낸 건수
public class TopicCheck {
    public static void main(String[] args) {
        Properties props = new Properties();
        props.put("bootstrap.servers", "localhost:19092,localhost:19093,localhost:19094");
        props.put("key.deserializer", StringDeserializer.class.getName());
        props.put("value.deserializer", StringDeserializer.class.getName());

        TreeMap<Integer, Integer> seen = new TreeMap<>();
        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props)) {
            TopicPartition tp = new TopicPartition(args[0], 0);
            consumer.assign(Collections.singletonList(tp));
            consumer.seekToBeginning(Collections.singletonList(tp));
            long end = consumer.endOffsets(Collections.singletonList(tp)).get(tp);
            while (consumer.position(tp) < end) {
                for (ConsumerRecord<String, String> r : consumer.poll(Duration.ofMillis(500))) {
                    seen.merge(Integer.valueOf(r.value()), 1, Integer::sum);
                }
            }
        }
        System.out.println(summary(seen, Integer.parseInt(args[1])));
    }

    static String summary(TreeMap<Integer, Integer> seen, int sent) {
        int stored = 0;
        int duplicated = 0;
        for (int n : seen.values()) {
            stored += n;
            duplicated += n - 1;
        }
        return "저장 " + stored + "건, 유실 " + (sent - seen.size())
                + "건, 중복 " + duplicated + "건";
    }
}
