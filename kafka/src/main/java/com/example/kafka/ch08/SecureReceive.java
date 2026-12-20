package com.example.kafka.ch08;

import java.time.Duration;
import java.util.Collections;
import java.util.Properties;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;

// report 사용자로 접속해 10초 동안 메시지를 읽는다.
public class SecureReceive {

    public static void main(String[] args) throws Exception {
        Properties props = SecureConfig.forUser("report");
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "report-app");
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(
                props, new StringDeserializer(), new StringDeserializer())) {
            consumer.subscribe(Collections.singletonList("ch08-orders"));
            long end = System.currentTimeMillis() + 10_000;
            while (System.currentTimeMillis() < end) {
                for (ConsumerRecord<String, String> r : consumer.poll(Duration.ofMillis(500))) {
                    System.out.println("받음 " + r.value() + " 오프셋 " + r.offset());
                }
            }
        }
    }
}
