package com.example.kafka.ch07;

import java.util.Properties;
import java.util.concurrent.ExecutionException;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.serialization.StringSerializer;

// 같은 토픽에 acks 와 재시도를 바꿔 보내고 결과를 비교한다.
public class MinIsrDemo {

    public static void main(String[] args) {
        String topic = args.length > 0 ? args[0] : "ch07-minisr";
        send(topic, "all", "0");                // 재시도하지 않는다
        send(topic, "all", "2147483647");       // 기본 재시도 횟수
        send(topic, "1", "0");                  // 리더만 확인한다
    }

    static void send(String topic, String acks, String retries) {
        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
                "localhost:29092,localhost:29093,localhost:29094");
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.ACKS_CONFIG, acks);
        props.put(ProducerConfig.RETRIES_CONFIG, retries);
        // 멱등 생산자는 acks=all 과 재시도를 요구하므로 비교할 때만 끈다
        props.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, "false");
        // 재시도를 포함해 5초까지만 기다린다(기본값은 120초)
        props.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, "3000");
        props.put(ProducerConfig.DELIVERY_TIMEOUT_MS_CONFIG, "5000");
        long start = System.nanoTime();
        String result;
        try (KafkaProducer<String, String> producer = new KafkaProducer<>(props)) {
            RecordMetadata m = producer.send(new ProducerRecord<>(topic, "hello")).get();
            result = "성공, 오프셋 " + m.offset();
        } catch (ExecutionException e) {
            result = "실패\n    " + e.getCause();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            result = "중단";
        }
        System.out.printf("acks=%s, retries=%s: %s (%dms)%n", acks, retries, result,
                (System.nanoTime() - start) / 1_000_000);
    }
}
