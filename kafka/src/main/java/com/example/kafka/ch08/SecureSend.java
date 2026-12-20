package com.example.kafka.ch08;

import java.util.Properties;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.serialization.StringSerializer;

// order 사용자로 접속해 메시지 세 건을 보낸다.
public class SecureSend {

    public static void main(String[] args) throws Exception {
        Properties props = SecureConfig.forUser("order");
        try (KafkaProducer<String, String> producer = new KafkaProducer<>(
                props, new StringSerializer(), new StringSerializer())) {
            for (int i = 1; i <= 3; i++) {
                RecordMetadata m = producer.send(
                        new ProducerRecord<>("ch08-orders", "order-" + i)).get();
                System.out.println("보냄 order-" + i + " 오프셋 " + m.offset());
            }
        }
    }
}
