package com.example.kafka.ch04;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;

// 커밋 시점에 따른 유실과 중복을 재현한다.
// 사용법: CommitDemo <before|after|auto> [이 거래를 처리하기 직전에 강제 종료할 거래번호]
public class CommitDemo {
    public static void main(String[] args) throws Exception {
        String mode = args[0];
        String haltAt = args.length > 1 ? args[1] : "";

        Map<String, Object> props = new HashMap<>();
        props.put("bootstrap.servers", "localhost:9092");
        props.put("group.id", "ch04-" + mode);
        props.put("auto.offset.reset", "earliest");
        props.put("enable.auto.commit", mode.equals("auto"));
        props.put("session.timeout.ms", "6000"); // 강제 종료한 소비자가 6초 뒤 그룹에서 빠지게 한다.

        try (KafkaConsumer<String, String> consumer =
                 new KafkaConsumer<>(props, new StringDeserializer(), new StringDeserializer())) {
            consumer.subscribe(Collections.singleton("ch04-commit"));
            int empty = 0;
            while (empty < 3) { // 배정받은 뒤 빈 응답이 세 번 이어지면 끝낸다.
                ConsumerRecords<String, String> records = consumer.poll(Duration.ofSeconds(1));
                if (records.isEmpty()) {
                    empty += consumer.assignment().isEmpty() ? 0 : 1;
                    continue;
                }
                System.out.println("읽음: " + records.count() + "건");
                if (mode.equals("before")) {
                    consumer.commitSync(); // 처리하기 전에 커밋한다.
                }
                for (ConsumerRecord<String, String> r : records) {
                    if (r.key().equals(haltAt)) {
                        System.out.println(haltAt + " 처리 직전에 강제 종료합니다.");
                        Runtime.getRuntime().halt(1); // close와 finally가 실행되지 않는다.
                    }
                    process(mode, r);
                }
                if (mode.equals("after")) {
                    consumer.commitSync(); // 모두 처리한 뒤에 커밋한다.
                }
            }
        }
        System.out.println("정상 종료");
    }

    // 처리한 거래번호를 파일에 한 줄씩 남긴다.
    static void process(String mode, ConsumerRecord<String, String> r) throws Exception {
        Path file = Paths.get("work/ch04-" + mode + ".txt");
        Files.createDirectories(file.getParent());
        Files.write(file, Collections.singleton(r.key()), StandardCharsets.UTF_8,
            StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        System.out.println("처리: offset=" + r.offset() + " " + r.key());
    }
}
