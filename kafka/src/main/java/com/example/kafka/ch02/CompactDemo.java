package com.example.kafka.ch02;

import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;

// 로그 압축(cleanup.policy=compact) 전후에 남아 있는 메시지를 비교한다.
public class CompactDemo {
    private static final String TOPIC = "ch02-compact";

    public static void main(String[] args) throws Exception {
        Properties props = new Properties();
        props.put("bootstrap.servers", "localhost:9092");
        props.put("key.serializer", StringSerializer.class.getName());
        props.put("value.serializer", StringSerializer.class.getName());

        Map<String, String> configs = new HashMap<>();
        configs.put("cleanup.policy", "compact");
        // 아래 두 값은 결과를 빨리 보려고 줄인 실습용 값이다.
        configs.put("segment.ms", "1000");                 // 1초가 지나면 새 세그먼트로 넘긴다
        configs.put("min.cleanable.dirty.ratio", "0.01");  // 중복이 조금만 있어도 정리한다

        try (AdminClient admin = AdminClient.create(props);
             KafkaProducer<String, String> producer = new KafkaProducer<>(props)) {
            admin.createTopics(Collections.singletonList(
                    new NewTopic(TOPIC, 1, (short) 1).configs(configs))).all().get();

            for (int i = 1; i <= 3; i++) {
                producer.send(new ProducerRecord<>(TOPIC, "110-001", "잔액 " + i * 1000)).get();
                producer.send(new ProducerRecord<>(TOPIC, "110-002", "잔액 " + i * 2000)).get();
            }
            producer.send(new ProducerRecord<>(TOPIC, "110-002", null)).get(); // 삭제 표시
            print("1. 보낸 직후");

            Thread.sleep(30_000);
            print("2. 30초 뒤");

            // 새 메시지를 저장할 때 세그먼트가 바뀌고, 앞의 세그먼트가 정리 대상이 된다.
            producer.send(new ProducerRecord<>(TOPIC, "110-003", "잔액 500")).get();
            producer.send(new ProducerRecord<>(TOPIC, "110-003", "잔액 700")).get();
            Thread.sleep(30_000);
            print("3. 새 메시지 2건을 보내고 30초 뒤");
        }
    }

    private static void print(String title) {
        Properties props = new Properties();
        props.put("bootstrap.servers", "localhost:9092");
        props.put("key.deserializer", StringDeserializer.class.getName());
        props.put("value.deserializer", StringDeserializer.class.getName());
        System.out.println(title);
        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props)) {
            TopicPartition tp = new TopicPartition(TOPIC, 0);
            consumer.assign(Collections.singletonList(tp));
            consumer.seekToBeginning(Collections.singletonList(tp));
            for (int i = 0; i < 4; i++) {
                for (ConsumerRecord<String, String> r : consumer.poll(Duration.ofMillis(500))) {
                    System.out.printf("  offset=%d %s %s%n", r.offset(), r.key(), r.value());
                }
            }
        }
    }
}
