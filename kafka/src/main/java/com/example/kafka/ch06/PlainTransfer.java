package com.example.kafka.ch06;

import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;

// 트랜잭션 없이 읽기-처리-쓰기를 한다.
// 사용법: PlainTransfer [이 거래를 처리하기 직전에 강제 종료할 거래번호]
public class PlainTransfer {
    public static void main(String[] args) {
        String haltAt = args.length > 0 ? args[0] : "";
        Map<String, Object> props = new HashMap<>();
        props.put("bootstrap.servers", "localhost:9092");
        Map<String, Object> consumerProps = new HashMap<>(props);
        consumerProps.put("group.id", "ch06-plain");
        consumerProps.put("auto.offset.reset", "earliest");
        consumerProps.put("enable.auto.commit", "false");
        consumerProps.put("session.timeout.ms", "6000");

        try (KafkaProducer<String, String> producer =
                 new KafkaProducer<>(props, new StringSerializer(), new StringSerializer());
             KafkaConsumer<String, String> consumer = new KafkaConsumer<>(
                 consumerProps, new StringDeserializer(), new StringDeserializer())) {
            consumer.subscribe(Collections.singleton("ch06-in"));
            int done = 0;
            while (done < 5) {
                ConsumerRecords<String, String> records = consumer.poll(Duration.ofSeconds(1));
                for (ConsumerRecord<String, String> r : records) {
                    if (r.key().equals(haltAt)) {
                        producer.flush(); // 앞에서 보낸 메시지는 브로커에 저장된 상태다.
                        System.out.println(haltAt + " 처리 직전에 강제 종료합니다.");
                        Runtime.getRuntime().halt(1);
                    }
                    String value = "입금 " + r.value();
                    producer.send(new ProducerRecord<>("ch06-plain-out", r.key(), value));
                    System.out.println("보냄: " + r.key());
                    done++;
                }
                producer.flush();
                consumer.commitSync(); // 오프셋은 보낸 뒤에 따로 커밋한다.
            }
        }
    }
}
