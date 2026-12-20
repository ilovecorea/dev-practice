package com.example.kafka.ch03;

import java.util.Properties;
import java.util.concurrent.ExecutionException;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;

// 브로커가 응답하지 않을 때 send() 의 결과가 언제 실패로 정해지는지 확인한다.
// 인자: 토픽. 실행하는 동안 다른 터미널에서 브로커를 멈춘다.
public class DeliveryTimeout {
    public static void main(String[] args) throws Exception {
        Properties props = new Properties();
        props.put("bootstrap.servers", "localhost:19092,localhost:19093,localhost:19094");
        props.put("key.serializer", StringSerializer.class.getName());
        props.put("value.serializer", StringSerializer.class.getName());
        // delivery.timeout.ms 는 linger.ms + request.timeout.ms 보다 작을 수 없다.
        props.put("request.timeout.ms", "2000");
        props.put("delivery.timeout.ms", "6000"); // 기본값은 120000(2분)

        try (Producer<String, String> producer = new KafkaProducer<>(props)) {
            for (int i = 1; i <= 10; i++) {
                long start = System.nanoTime();
                String result;
                try {
                    result = "성공 offset=" + producer.send(
                            new ProducerRecord<>(args[0], "거래 " + i)).get().offset();
                } catch (ExecutionException e) {
                    result = "실패 " + e.getCause();
                }
                System.out.printf("%d번 %d ms %s%n",
                        i, (System.nanoTime() - start) / 1_000_000, result);
                Thread.sleep(1000);
            }
        }
    }
}
