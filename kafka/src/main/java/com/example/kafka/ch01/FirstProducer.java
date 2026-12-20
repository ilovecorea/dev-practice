package com.example.kafka.ch01;

import java.util.Properties;
import java.util.concurrent.ExecutionException;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.serialization.StringSerializer;

// 메시지 3건을 보내고, 건마다 저장된 파티션과 오프셋을 출력한다.
// 인자로 브로커 주소를 받는다. 생략하면 localhost:9092 다.
public class FirstProducer {
    static final String TOPIC = "ch01-hello";

    public static void main(String[] args) throws Exception {
        String servers = args.length > 0 ? args[0] : "localhost:9092";

        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, servers);
        // 키와 값은 바이트로 전송되므로, 문자열을 바이트로 바꿀 클래스를 정한다.
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        // send() 가 토픽 정보를 기다리는 최대 시간. 기본값 60초를 실습용으로 줄였다.
        props.put(ProducerConfig.MAX_BLOCK_MS_CONFIG, "5000");

        // close() 는 아직 보내지 않은 메시지를 모두 보낸 뒤 연결을 닫는다.
        try (Producer<String, String> producer = new KafkaProducer<>(props)) {
            send(producer, 3);
        }
    }

    static void send(Producer<String, String> producer, int count)
            throws InterruptedException {
        for (int i = 1; i <= count; i++) {
            ProducerRecord<String, String> record =
                    new ProducerRecord<>(TOPIC, "key-" + i, "java-" + i);
            try {
                // send() 는 비동기다. get() 을 호출하면 브로커의 응답을 기다린다.
                RecordMetadata meta = producer.send(record).get();
                System.out.printf("보냄 partition=%d offset=%d value=%s%n",
                        meta.partition(), meta.offset(), record.value());
            } catch (ExecutionException e) {
                System.out.println("실패 " + e.getCause());
                return;
            }
        }
    }
}
