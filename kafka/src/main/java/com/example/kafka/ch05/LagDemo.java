package com.example.kafka.ch05;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.kafka.clients.admin.Admin;
import org.apache.kafka.clients.admin.ListOffsetsResult.ListOffsetsResultInfo;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.admin.OffsetSpec;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;

// 초당 110건 정도를 보내면서 소비자를 10초마다 하나씩 늘리고 지연을 출력한다.
// 사용법: LagDemo <파티션 수>
public class LagDemo {
    private static volatile boolean running = true;

    public static void main(String[] args) throws Exception {
        int partitions = Integer.parseInt(args[0]);
        String topic = "ch05-lag-" + System.currentTimeMillis(); // 실행할 때마다 새 토픽을 쓴다.
        Map<String, Object> props = new HashMap<>();
        props.put("bootstrap.servers", "localhost:9092");

        List<Thread> threads = new ArrayList<>();
        try (Admin admin = Admin.create(props)) {
            admin.createTopics(Collections.singleton(
                new NewTopic(topic, partitions, (short) 1))).all().get();
            threads.add(start(() -> produce(topic, partitions)));
            System.out.println("경과  소비자  지연(건)");
            long before = 0;
            for (int second = 0; second <= 40; second += 5) {
                Thread.sleep(second == 0 ? 0 : 5000);
                long lag = lag(admin, topic, partitions);
                System.out.printf("%3d초  %d개  %5d  (%+d)%n",
                    second, Math.max(1, (second + 9) / 10), lag, lag - before);
                before = lag;
                if (second % 10 == 0 && second < 40) {
                    threads.add(start(() -> consume(topic))); // 측정한 뒤에 하나 늘린다.
                }
            }
            running = false;
            for (Thread t : threads) {
                t.join();
            }
            admin.deleteTopics(Collections.singleton(topic)).all().get();
        }
    }

    static Thread start(Runnable r) {
        Thread t = new Thread(r);
        t.start();
        return t;
    }

    // 파티션마다 (마지막 오프셋 - 커밋한 오프셋)을 더한다.
    static long lag(Admin admin, String topic, int partitions) throws Exception {
        Map<TopicPartition, OffsetSpec> query = new HashMap<>();
        for (int p = 0; p < partitions; p++) {
            query.put(new TopicPartition(topic, p), OffsetSpec.latest());
        }
        Map<TopicPartition, ListOffsetsResultInfo> ends = admin.listOffsets(query).all().get();
        Map<TopicPartition, OffsetAndMetadata> committed =
            admin.listConsumerGroupOffsets(topic).partitionsToOffsetAndMetadata().get();
        long sum = 0;
        for (TopicPartition tp : query.keySet()) {
            OffsetAndMetadata c = committed.get(tp);
            sum += ends.get(tp).offset() - (c == null ? 0 : c.offset());
        }
        return sum;
    }

    static void produce(String topic, int partitions) {
        Map<String, Object> props = new HashMap<>();
        props.put("bootstrap.servers", "localhost:9092");
        try (KafkaProducer<String, String> producer =
                 new KafkaProducer<>(props, new StringSerializer(), new StringSerializer())) {
            for (int i = 0; running; i++) {
                producer.send(new ProducerRecord<>(topic, i % partitions, null, "m" + i));
                if (i % 12 == 0) { // 12건마다 0.1초를 쉰다.
                    sleep(100);
                }
            }
        }
    }

    // 한 건에 20ms가 걸리므로 소비자 하나는 초당 50건을 넘지 못한다.
    static void consume(String topic) {
        Map<String, Object> props = new HashMap<>();
        props.put("bootstrap.servers", "localhost:9092");
        props.put("group.id", topic);
        props.put("auto.offset.reset", "earliest");
        props.put("enable.auto.commit", "false");
        props.put("max.poll.records", "20");
        try (KafkaConsumer<String, String> consumer =
                 new KafkaConsumer<>(props, new StringDeserializer(), new StringDeserializer())) {
            consumer.subscribe(Collections.singleton(topic));
            while (running) {
                ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(100));
                for (ConsumerRecord<String, String> r : records) {
                    sleep(20);
                }
                if (!records.isEmpty()) {
                    consumer.commitSync();
                }
            }
        }
    }

    static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }
}
