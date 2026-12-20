package com.example.kafka.ch05;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import org.apache.kafka.clients.admin.Admin;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.errors.TopicExistsException;
import org.apache.kafka.common.serialization.StringSerializer;

// 토픽이 없으면 만들고 거래 메시지를 넣는다. 사용법: Seed <토픽> <파티션 수> <건수>
public class Seed {
    public static void main(String[] args) throws Exception {
        String topic = args[0];
        int partitions = Integer.parseInt(args[1]);
        int count = Integer.parseInt(args[2]);

        Map<String, Object> props = new HashMap<>();
        props.put("bootstrap.servers", "localhost:9092");
        try (Admin admin = Admin.create(props)) {
            NewTopic newTopic = new NewTopic(topic, partitions, (short) 1);
            admin.createTopics(Collections.singleton(newTopic)).all().get();
        } catch (ExecutionException e) {
            if (!(e.getCause() instanceof TopicExistsException)) {
                throw e;
            }
        }
        try (KafkaProducer<String, String> producer =
                 new KafkaProducer<>(props, new StringSerializer(), new StringSerializer())) {
            for (int i = 1; i <= count; i++) {
                String txId = String.format("T%04d", i);
                producer.send(new ProducerRecord<>(topic, i % partitions, txId, "" + i * 1000));
            }
        }
        System.out.println(topic + " 토픽에 " + count + "건을 넣었습니다.");
    }
}
