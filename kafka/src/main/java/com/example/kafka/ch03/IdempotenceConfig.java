package com.example.kafka.ch03;

import java.util.Properties;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.KafkaException;
import org.apache.kafka.common.serialization.StringSerializer;

// acks 와 enable.idempotence 를 함께 적었을 때 실제로 적용되는 값을 확인한다. 브로커는 필요 없다.
public class IdempotenceConfig {
    public static void main(String[] args) {
        show("설정 없음");
        show("acks=1", "acks", "1");
        show("acks=1, enable.idempotence=true", "acks", "1", "enable.idempotence", "true");
    }

    private static void show(String title, String... extra) {
        Properties props = new Properties();
        props.put("bootstrap.servers", "localhost:19092");
        props.put("key.serializer", StringSerializer.class.getName());
        props.put("value.serializer", StringSerializer.class.getName());
        for (int i = 0; i < extra.length; i += 2) {
            props.put(extra[i], extra[i + 1]);
        }
        System.out.println(title);
        try (KafkaProducer<String, String> producer = new KafkaProducer<>(props)) {
            // ProducerConfig 는 KafkaProducer 와 같은 규칙으로 설정을 해석한다.
            ProducerConfig config = new ProducerConfig(props);
            System.out.println("  acks=" + config.getString("acks")
                    + ", enable.idempotence=" + config.getBoolean("enable.idempotence")
                    + ", retries=" + config.getInt("retries"));
        } catch (KafkaException e) {
            System.out.println("  " + e);
        }
    }
}
