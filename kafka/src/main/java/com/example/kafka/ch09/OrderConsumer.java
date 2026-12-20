package com.example.kafka.ch09;

import java.time.Duration;
import java.util.Collections;
import java.util.Properties;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;

// 메시지 한 건마다 인자로 받은 시간(ms)만큼 처리한다. Ctrl+C 로 끝낸다.
public class OrderConsumer {

    public static void main(String[] args) throws Exception {
        long work = Long.parseLong(args[0]);
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                "localhost:49092,localhost:49093");
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "order-app");
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false");
        props.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, "50");
        KafkaConsumer<String, String> consumer = new KafkaConsumer<>(
                props, new StringDeserializer(), new StringDeserializer());
        Thread main = Thread.currentThread();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            consumer.wakeup();                  // poll 을 깨워 정상 종료한다
            try {
                main.join(5000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }));
        try {
            consumer.subscribe(Collections.singletonList("ch09-orders"));
            while (true) {
                for (ConsumerRecord<String, String> r : consumer.poll(Duration.ofMillis(500))) {
                    Thread.sleep(work);
                }
                consumer.commitSync();
            }
        } catch (org.apache.kafka.common.errors.WakeupException e) {
            System.out.println("소비자 종료");
        } finally {
            consumer.close();
        }
    }
}
