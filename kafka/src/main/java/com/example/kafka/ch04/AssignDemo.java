package com.example.kafka.ch04;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;

// 한 그룹에 소비자를 N개 띄우고 배정된 파티션을 출력한다. 사용법: AssignDemo <토픽> <소비자 수>
public class AssignDemo {
    public static void main(String[] args) throws Exception {
        String topic = args[0];
        int members = Integer.parseInt(args[1]);

        List<Thread> threads = new ArrayList<>();
        for (int i = 1; i <= members; i++) {
            String name = "consumer-" + i;
            // KafkaConsumer는 스레드에 안전하지 않으므로 스레드마다 하나씩 만든다.
            Thread t = new Thread(() -> run(topic, name), name);
            threads.add(t);
            t.start();
        }
        for (Thread t : threads) {
            t.join();
        }
    }

    static void run(String topic, String name) {
        Map<String, Object> props = new HashMap<>();
        props.put("bootstrap.servers", "localhost:9092");
        props.put("group.id", "ch04-assign");
        props.put("client.id", name);
        try (KafkaConsumer<String, String> consumer =
                 new KafkaConsumer<>(props, new StringDeserializer(), new StringDeserializer())) {
            consumer.subscribe(Collections.singleton(topic));
            long end = System.currentTimeMillis() + 15_000;
            while (System.currentTimeMillis() < end) {
                consumer.poll(Duration.ofMillis(200)); // 배정도 poll 안에서 처리된다.
            }
            System.out.println(name + " -> " + consumer.assignment());
        }
    }
}
