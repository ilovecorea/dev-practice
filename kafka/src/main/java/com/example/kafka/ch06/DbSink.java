package com.example.kafka.ch06;

import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;

// Kafka 트랜잭션 안에서 DB를 함께 고친다. 사용법: DbSink <naive|txid|offset>
public class DbSink {
    private static final TopicPartition IN = new TopicPartition("ch06-db-in", 0);

    // DB를 흉내 낸 객체. 메서드 하나가 DB 트랜잭션 하나라고 본다.
    static class FakeDb {
        long balance;
        long nextOffset;
        final Set<String> txIds = new HashSet<>();

        // 잔액만 고친다.
        void deposit(long amount) {
            balance += amount;
        }

        // 거래번호를 함께 저장한다. 이미 있는 거래번호면 고치지 않는다(유일 키 위반에 해당).
        boolean depositOnce(String txId, long amount) {
            if (!txIds.add(txId)) {
                return false;
            }
            balance += amount;
            return true;
        }

        // 다음에 읽을 오프셋을 함께 저장한다.
        void depositWithOffset(long amount, long next) {
            balance += amount;
            nextOffset = next;
        }
    }

    public static void main(String[] args) {
        FakeDb db = new FakeDb(); // DB는 프로그램이 다시 시작해도 남아 있다.
        String group = "ch06-db-" + args[0];
        System.out.println("-- 첫 실행: Kafka 트랜잭션을 취소한다");
        run(args[0], group, db, true);
        System.out.println("-- 다시 실행");
        run(args[0], group, db, false);
        System.out.println(args[0] + " 잔액: " + db.balance + " (맞는 값 6000)");
    }

    static void run(String mode, String group, FakeDb db, boolean fail) {
        Map<String, Object> props = new HashMap<>();
        props.put("bootstrap.servers", "localhost:9092");
        Map<String, Object> producerProps = new HashMap<>(props);
        producerProps.put("transactional.id", group);
        props.put("group.id", group);
        props.put("auto.offset.reset", "earliest");
        props.put("enable.auto.commit", "false");

        try (KafkaProducer<String, String> producer =
                 new KafkaProducer<>(producerProps, new StringSerializer(), new StringSerializer());
             KafkaConsumer<String, String> consumer =
                 new KafkaConsumer<>(props, new StringDeserializer(), new StringDeserializer())) {
            producer.initTransactions();
            consumer.assign(Collections.singleton(IN));
            if (mode.equals("offset")) {
                consumer.seek(IN, db.nextOffset); // Kafka가 아니라 DB에 저장한 위치부터 읽는다.
            }
            ConsumerRecords<String, String> records = consumer.poll(Duration.ofSeconds(5));
            System.out.println("읽음: " + records.count() + "건");
            if (records.isEmpty()) {
                return;
            }
            producer.beginTransaction();
            long next = 0;
            for (ConsumerRecord<String, String> r : records) {
                long amount = Long.parseLong(r.value());
                next = r.offset() + 1;
                if (mode.equals("txid")) {
                    boolean applied = db.depositOnce(r.key(), amount);
                    System.out.println(r.key() + (applied ? " 반영" : " 건너뜀"));
                } else if (mode.equals("offset")) {
                    db.depositWithOffset(amount, next);
                } else {
                    db.deposit(amount);
                }
                producer.send(new ProducerRecord<>("ch06-db-out", r.key(), "입금 완료"));
            }
            producer.sendOffsetsToTransaction(
                Collections.singletonMap(IN, new OffsetAndMetadata(next)),
                consumer.groupMetadata());
            if (fail) {
                producer.abortTransaction();
                System.out.println("Kafka 트랜잭션 취소, DB 잔액은 " + db.balance);
            } else {
                producer.commitTransaction();
                System.out.println("Kafka 트랜잭션 커밋, DB 잔액은 " + db.balance);
            }
        }
    }
}
