package com.example.kafka.ch04;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.errors.WakeupException;
import org.apache.kafka.common.serialization.StringDeserializer;

// 처리한 뒤 커밋하고, 거래번호로 중복을 거르고, Ctrl+C를 누르면 정리하고 끝나는 소비자.
public class DedupConsumer {
    private final Consumer<String, String> consumer;
    private final Path ledger; // 처리 결과를 "거래번호,금액"으로 남기는 파일. 실무의 DB 테이블 자리다.
    final Map<String, Long> done = new LinkedHashMap<>();

    DedupConsumer(Consumer<String, String> consumer, Path ledger) throws IOException {
        this.consumer = consumer;
        this.ledger = ledger;
        if (Files.exists(ledger)) { // 다시 실행하면 이전에 처리한 거래를 읽어 들인다.
            for (String line : Files.readAllLines(ledger)) {
                String[] f = line.split(",");
                done.put(f[0], Long.parseLong(f[1]));
            }
        }
    }

    public static void main(String[] args) throws IOException {
        Map<String, Object> props = new HashMap<>();
        props.put("bootstrap.servers", "localhost:9092");
        props.put("group.id", "ch04-dedup");
        props.put("auto.offset.reset", "earliest");
        props.put("enable.auto.commit", "false");
        KafkaConsumer<String, String> consumer =
            new KafkaConsumer<>(props, new StringDeserializer(), new StringDeserializer());

        Thread main = Thread.currentThread();
        // 종료 신호(Ctrl+C, kill)를 받으면 JVM이 별도 스레드에서 이 코드를 실행한다.
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("종료 신호를 받았습니다.");
            consumer.wakeup(); // 메시지를 기다리던 poll을 바로 끝낸다.
            try {
                main.join(); // main 스레드가 close를 마칠 때까지 JVM 종료를 미룬다.
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }));
        Files.createDirectories(Paths.get("work"));
        new DedupConsumer(consumer, Paths.get("work/ch04-ledger.txt")).run("ch04-dedup");
    }

    void run(String topic) throws IOException {
        try {
            consumer.subscribe(Collections.singleton(topic));
            while (true) {
                ConsumerRecords<String, String> records = consumer.poll(Duration.ofSeconds(60));
                for (ConsumerRecord<String, String> r : records) {
                    handle(r);
                }
                if (!records.isEmpty()) {
                    consumer.commitSync();
                }
            }
        } catch (WakeupException e) {
            System.out.println("poll을 끝냈습니다.");
        } finally {
            consumer.close(); // 그룹에서 나간다고 브로커에 알린다.
            System.out.println("소비자를 닫았습니다. " + done.size() + "건, 합계 " + total());
        }
    }

    private void handle(ConsumerRecord<String, String> r) throws IOException {
        if (done.containsKey(r.key())) {
            System.out.println("건너뜀: offset=" + r.offset() + " " + r.key());
            return;
        }
        Files.write(ledger, Collections.singleton(r.key() + "," + r.value()),
            StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        done.put(r.key(), Long.parseLong(r.value()));
        System.out.println("처리: offset=" + r.offset() + " " + r.key());
    }

    long total() {
        return done.values().stream().mapToLong(Long::longValue).sum();
    }
}
