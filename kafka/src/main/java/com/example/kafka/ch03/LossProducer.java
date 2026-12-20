package com.example.kafka.ch03;

import java.util.Properties;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;

// 번호를 붙인 메시지를 20ms 간격으로 보내고, 성공과 실패로 통보받은 건수를 센다.
// 인자: 토픽, 건수, 추가 설정(이름=값) ...
public class LossProducer {
    final AtomicInteger success = new AtomicInteger();
    final AtomicInteger failure = new AtomicInteger();

    public static void main(String[] args) throws Exception {
        String topic = args[0];
        int count = Integer.parseInt(args[1]);

        Properties props = new Properties();
        props.put("bootstrap.servers", "localhost:19092,localhost:19093,localhost:19094");
        props.put("key.serializer", StringSerializer.class.getName());
        props.put("value.serializer", StringSerializer.class.getName());
        for (int i = 2; i < args.length; i++) {
            String[] kv = args[i].split("=", 2);
            props.put(kv[0], kv[1]);
        }

        LossProducer counter = new LossProducer();
        try (Producer<String, String> producer = new KafkaProducer<>(props)) {
            for (int i = 1; i <= count; i++) {
                counter.send(producer, topic, i);
                Thread.sleep(20);
            }
        } // close() 가 남은 메시지의 결과까지 기다린다
        System.out.println("보냄 " + count + "건, 성공 " + counter.success
                + "건, 실패 " + counter.failure + "건");
    }

    void send(Producer<String, String> producer, String topic, int number) {
        producer.send(new ProducerRecord<>(topic, String.valueOf(number)), (meta, e) -> {
            if (e == null) {
                success.incrementAndGet();
            } else if (failure.incrementAndGet() == 1) {
                System.out.println("첫 실패: " + e);
            }
        });
    }
}
