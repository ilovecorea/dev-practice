package com.example.kafka.ch02;

import java.util.Collections;
import java.util.Properties;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.NewPartitions;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.apache.kafka.common.utils.Utils;

// 파티션을 3개에서 6개로 늘리기 전후에 같은 키가 저장되는 파티션을 비교한다.
public class ExpandPartition {
    private static final String TOPIC = "ch02-expand";
    private static final String[] KEYS =
            {"110-001", "110-002", "110-003", "110-004", "110-005", "110-006"};

    public static void main(String[] args) throws Exception {
        Properties props = new Properties();
        props.put("bootstrap.servers", "localhost:9092");
        try (AdminClient admin = AdminClient.create(props)) {
            admin.createTopics(Collections.singletonList(new NewTopic(TOPIC, 3, (short) 1)))
                    .all().get();
            send(3);
            admin.createPartitions(
                    Collections.singletonMap(TOPIC, NewPartitions.increaseTo(6))).all().get();
            Thread.sleep(1000); // 늘어난 파티션 정보가 반영되기를 기다린다
            send(6);
            admin.deleteTopics(Collections.singletonList(TOPIC)).all().get();
        }
    }

    private static void send(int partitions) throws Exception {
        Properties props = new Properties();
        props.put("bootstrap.servers", "localhost:9092");
        props.put("key.serializer", StringSerializer.class.getName());
        props.put("value.serializer", StringSerializer.class.getName());
        System.out.println("파티션 " + partitions + "개");
        try (KafkaProducer<String, String> producer = new KafkaProducer<>(props)) {
            for (String key : KEYS) {
                int actual = producer.send(new ProducerRecord<>(TOPIC, key, "거래"))
                        .get().partition();
                System.out.printf("  key=%s 저장된 파티션=%d 계산한 파티션=%d%n",
                        key, actual, partitionFor(key, partitions));
            }
        }
    }

    // 기본 파티셔너와 같은 계산: 키 바이트의 murmur2 해시를 파티션 수로 나눈 나머지
    static int partitionFor(String key, int partitions) {
        byte[] bytes = new StringSerializer().serialize(TOPIC, key);
        return Utils.toPositive(Utils.murmur2(bytes)) % partitions;
    }
}
