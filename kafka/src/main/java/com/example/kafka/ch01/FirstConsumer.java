package com.example.kafka.ch01;

import java.time.Duration;
import java.util.Collections;
import java.util.Properties;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;

// ch01-hello 토픽의 메시지를 10초 동안 읽어 출력하고 종료한다.
public class FirstConsumer {
    static final String TOPIC = "ch01-hello";

    public static void main(String[] args) {
        String servers = args.length > 0 ? args[0] : "localhost:9092";

        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, servers);
        // 그룹 이름. Kafka는 어디까지 읽었는지를 그룹마다 저장한다.
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "ch01-group");
        // 그룹에 저장된 위치가 없으면 맨 처음부터 읽는다. 기본값 latest 는 새 메시지만 읽는다.
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class.getName());

        try (Consumer<String, String> consumer = new KafkaConsumer<>(props)) {
            consumer.subscribe(Collections.singletonList(TOPIC));
            long end = System.currentTimeMillis() + 10_000;
            int total = 0;
            while (System.currentTimeMillis() < end) {
                total += pollOnce(consumer);
            }
            System.out.println("읽은 메시지 " + total + "건");
        }
    }

    // 한 번 가져온 메시지를 출력하고 건수를 돌려준다. 메시지가 없으면 최대 1초 기다린다.
    static int pollOnce(Consumer<String, String> consumer) {
        int count = 0;
        for (ConsumerRecord<String, String> r : consumer.poll(Duration.ofSeconds(1))) {
            System.out.printf("받음 partition=%d offset=%d key=%s value=%s%n",
                    r.partition(), r.offset(), r.key(), r.value());
            count++;
        }
        return count;
    }
}
