package com.example.kafka.ch03;

import java.util.Properties;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;

// 메시지 1,000건을 세 방법으로 보내 걸린 시간을 비교한다. 인자: 토픽
public class SendStyles {
    private static final int COUNT = 1000;

    public static void main(String[] args) throws Exception {
        String topic = args[0];
        Properties props = new Properties();
        props.put("bootstrap.servers", "localhost:19092,localhost:19093,localhost:19094");
        props.put("key.serializer", StringSerializer.class.getName());
        props.put("value.serializer", StringSerializer.class.getName());

        try (Producer<String, String> producer = new KafkaProducer<>(props)) {
            producer.send(new ProducerRecord<>(topic, "준비")).get(); // 첫 연결 시간을 빼려고 보낸다

            // 1. 결과를 확인하지 않는다. 실패해도 프로그램에서 알 수 없다.
            long start = System.nanoTime();
            for (int i = 0; i < COUNT; i++) {
                producer.send(new ProducerRecord<>(topic, "메시지 " + i));
            }
            producer.flush(); // 버퍼에 남은 메시지를 모두 보내고 응답을 기다린다
            print("결과 확인 안 함", start);

            // 2. 건마다 get() 으로 응답을 기다린다. 다음 메시지는 응답이 온 뒤에 보낸다.
            start = System.nanoTime();
            for (int i = 0; i < COUNT; i++) {
                producer.send(new ProducerRecord<>(topic, "메시지 " + i)).get();
            }
            print("동기(get)", start);

            // 3. 콜백으로 결과를 받는다. 콜백은 전송 스레드에서 실행되므로 짧게 끝낸다.
            AtomicInteger failed = new AtomicInteger();
            start = System.nanoTime();
            for (int i = 0; i < COUNT; i++) {
                producer.send(new ProducerRecord<>(topic, "메시지 " + i), (meta, e) -> {
                    if (e != null) {
                        failed.incrementAndGet();
                    }
                });
            }
            producer.flush();
            print("콜백(실패 " + failed + "건)", start);
        }
    }

    private static void print(String name, long start) {
        System.out.printf("%s: %d ms%n", name, (System.nanoTime() - start) / 1_000_000);
    }
}
