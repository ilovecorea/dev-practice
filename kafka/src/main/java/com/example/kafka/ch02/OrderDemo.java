package com.example.kafka.ch02;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.PartitionInfo;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;

// 계좌 3개의 거래 9건을 보낸 순서와 읽은 순서를 비교한다.
// 인자: 토픽 이름, key(계좌번호를 키로 보냄) 또는 nokey(키 없이 보냄)
public class OrderDemo {
    private static final String[] ACCOUNTS = {"110-001", "110-002", "110-003"};

    public static void main(String[] args) {
        String topic = args[0];
        boolean useKey = "key".equals(args[1]);

        Properties p = new Properties();
        p.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        p.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        p.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        try (KafkaProducer<String, String> producer = new KafkaProducer<>(p)) {
            for (int i = 1; i <= 9; i++) {
                String account = ACCOUNTS[(i - 1) % 3];
                String key = useKey ? account : null;
                producer.send(new ProducerRecord<>(topic, key, i + "번 " + account));
            }
        }
        System.out.println("보낸 순서: 1 2 3 4 5 6 7 8 9");
        readAll(topic);
    }

    private static void readAll(String topic) {
        Properties c = new Properties();
        c.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        c.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        c.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class.getName());
        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(c)) {
            // 그룹 없이 모든 파티션을 직접 지정해 처음부터 읽는다.
            List<TopicPartition> parts = new ArrayList<>();
            for (PartitionInfo info : consumer.partitionsFor(topic)) {
                parts.add(new TopicPartition(topic, info.partition()));
            }
            consumer.assign(parts);
            consumer.seekToBeginning(parts);

            StringBuilder order = new StringBuilder("읽은 순서:");
            for (int i = 0; i < 5; i++) {
                for (ConsumerRecord<String, String> r : consumer.poll(Duration.ofMillis(500))) {
                    System.out.printf("partition=%d offset=%d %s%n",
                            r.partition(), r.offset(), r.value());
                    order.append(' ').append(r.value().charAt(0));
                }
            }
            System.out.println(order);
        }
    }
}
