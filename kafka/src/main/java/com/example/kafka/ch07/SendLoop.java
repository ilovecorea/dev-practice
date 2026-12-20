package com.example.kafka.ch07;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Properties;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.serialization.StringSerializer;

// 0.2초마다 한 건씩 보내며, 응답이 1초 넘게 걸린 건과 실패한 건을 출력한다.
// 인자: 토픽, 보낼 건수, 재시도를 포함해 기다릴 시간(ms, 기본값 120000)
public class SendLoop {

    public static void main(String[] args) throws Exception {
        String topic = args[0];
        int count = Integer.parseInt(args[1]);
        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
                "localhost:29092,localhost:29093,localhost:29094");
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.ACKS_CONFIG, "all");
        if (args.length > 2) {
            props.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, "2000");
            props.put(ProducerConfig.DELIVERY_TIMEOUT_MS_CONFIG, args[2]);
        }
        int ok = 0;
        int fail = 0;
        long slowest = 0;
        try (KafkaProducer<String, String> producer = new KafkaProducer<>(props)) {
            for (int i = 1; i <= count; i++) {
                long start = System.nanoTime();
                try {
                    // 파티션을 번갈아 지정해 모든 리더에 쓴다
                    RecordMetadata m = producer.send(new ProducerRecord<>(
                            topic, i % 3, null, "order-" + i)).get();
                    long ms = (System.nanoTime() - start) / 1_000_000;
                    slowest = Math.max(slowest, ms);
                    ok++;
                    if (ms > 1000) {
                        print("order-" + i + " 파티션 " + m.partition() + " " + ms + "ms 걸림");
                    } else if (i % 50 == 0) {
                        print(i + "건째 전송 중");
                    }
                } catch (Exception e) {
                    fail++;
                    print("order-" + i + " 실패: " + e.getCause());
                }
                Thread.sleep(200);
            }
        }
        print("성공 " + ok + "건, 실패 " + fail + "건, 가장 느린 응답 " + slowest + "ms");
    }

    private static void print(String s) {
        System.out.println(LocalTime.now().truncatedTo(ChronoUnit.SECONDS) + " " + s);
    }
}
