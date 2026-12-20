package com.example.kafka.ch05;

import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.apache.kafka.clients.consumer.ConsumerRebalanceListener;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.errors.WakeupException;
import org.apache.kafka.common.serialization.StringDeserializer;

// 종료할 때까지 도는 그룹 구성원.
// 사용법: Member <그룹> <이름> <session.timeout.ms> [group.instance.id]
public class Member {
    public static void main(String[] args) {
        String name = args[1];
        Map<String, Object> props = new HashMap<>();
        props.put("bootstrap.servers", "localhost:9092");
        props.put("group.id", args[0]);
        props.put("client.id", name);
        props.put("session.timeout.ms", args[2]);
        if (args.length > 3) {
            props.put("group.instance.id", args[3]); // 정적 멤버십을 사용한다.
        }
        KafkaConsumer<String, String> consumer =
            new KafkaConsumer<>(props, new StringDeserializer(), new StringDeserializer());
        Thread main = Thread.currentThread();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            consumer.wakeup();
            try {
                main.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }));
        try {
            log(name, "시작");
            consumer.subscribe(Collections.singleton("ch05-six"), new ConsumerRebalanceListener() {
                @Override
                public void onPartitionsRevoked(Collection<TopicPartition> partitions) {
                    log(name, "회수 " + partitions.size() + "개");
                }

                @Override
                public void onPartitionsAssigned(Collection<TopicPartition> partitions) {
                    log(name, "배정 " + partitions.size() + "개");
                }
            });
            while (true) {
                consumer.poll(Duration.ofMillis(200));
            }
        } catch (WakeupException e) {
            log(name, "종료");
        } finally {
            consumer.close();
        }
    }

    static void log(String name, String message) {
        System.out.println(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
            + " " + name + " " + message);
    }
}
