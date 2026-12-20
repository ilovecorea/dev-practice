package com.example.kafka.ch04;

import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;

// 커밋한 오프셋이 없는 그룹이 어디부터 읽는지 본다. 사용법: ResetDemo <earliest|latest|none>
public class ResetDemo {
    public static void main(String[] args) {
        String reset = args[0];
        Map<String, Object> props = new HashMap<>();
        props.put("bootstrap.servers", "localhost:9092");
        // 실행할 때마다 새 그룹을 쓰고 커밋하지 않으므로 늘 "커밋한 오프셋이 없는" 상태다.
        props.put("group.id", "ch04-reset-" + System.currentTimeMillis());
        props.put("enable.auto.commit", "false");
        props.put("auto.offset.reset", reset);

        try (KafkaConsumer<String, String> consumer =
                 new KafkaConsumer<>(props, new StringDeserializer(), new StringDeserializer())) {
            consumer.subscribe(Collections.singleton("ch04-commit"));
            int count = 0;
            long end = System.currentTimeMillis() + 8_000;
            while (System.currentTimeMillis() < end) {
                count += consumer.poll(Duration.ofMillis(500)).count();
            }
            System.out.println(reset + ": " + count + "건을 읽었습니다.");
        }
    }
}
