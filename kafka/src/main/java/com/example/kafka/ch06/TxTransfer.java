package com.example.kafka.ch06;

import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.KafkaException;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.errors.ProducerFencedException;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;

// 읽기-처리-쓰기를 트랜잭션 하나로 묶는다.
// 사용법: TxTransfer [halt|error] [거래번호]
public class TxTransfer {
    private final Consumer<String, String> consumer;
    private final Producer<String, String> producer;
    private final String mode;
    private String failAt;

    TxTransfer(Consumer<String, String> consumer, Producer<String, String> producer,
               String mode, String failAt) {
        this.consumer = consumer;
        this.producer = producer;
        this.mode = mode;
        this.failAt = failAt;
    }

    public static void main(String[] args) {
        Map<String, Object> producerProps = new HashMap<>();
        producerProps.put("bootstrap.servers", "localhost:9092");
        producerProps.put("transactional.id", "ch06-transfer-1"); // 인스턴스마다 다른 고정 값을 준다.
        Map<String, Object> consumerProps = new HashMap<>();
        consumerProps.put("bootstrap.servers", "localhost:9092");
        consumerProps.put("group.id", "ch06-tx");
        consumerProps.put("auto.offset.reset", "earliest");
        consumerProps.put("enable.auto.commit", "false"); // 오프셋은 트랜잭션이 커밋한다.
        consumerProps.put("isolation.level", "read_committed");
        consumerProps.put("session.timeout.ms", "6000");

        try (KafkaProducer<String, String> producer =
                 new KafkaProducer<>(producerProps, new StringSerializer(), new StringSerializer());
             KafkaConsumer<String, String> consumer = new KafkaConsumer<>(
                 consumerProps, new StringDeserializer(), new StringDeserializer())) {
            producer.initTransactions(); // 같은 transactional.id로 열린 이전 트랜잭션을 취소한다.
            consumer.subscribe(Collections.singleton("ch06-in"));
            TxTransfer transfer = new TxTransfer(consumer, producer,
                args.length > 1 ? args[0] : "", args.length > 1 ? args[1] : "");
            int done = 0;
            while (done < 5) {
                done += transfer.runOnce();
            }
        }
    }

    // 한 번 읽은 묶음을 트랜잭션 하나로 처리하고, 커밋한 건수를 돌려준다.
    int runOnce() {
        ConsumerRecords<String, String> records = consumer.poll(Duration.ofSeconds(1));
        if (records.isEmpty()) {
            return 0;
        }
        producer.beginTransaction();
        try {
            Map<TopicPartition, OffsetAndMetadata> offsets = new HashMap<>();
            for (ConsumerRecord<String, String> r : records) {
                if (r.key().equals(failAt)) {
                    fail();
                }
                producer.send(new ProducerRecord<>("ch06-tx-out", r.key(), "입금 " + r.value()));
                System.out.println("보냄: " + r.key());
                offsets.put(new TopicPartition(r.topic(), r.partition()),
                    new OffsetAndMetadata(r.offset() + 1)); // 다음에 읽을 위치
            }
            // 소비자의 오프셋도 같은 트랜잭션에 넣는다. consumer.commitSync()는 호출하지 않는다.
            producer.sendOffsetsToTransaction(offsets, consumer.groupMetadata());
            producer.commitTransaction();
            System.out.println("트랜잭션 커밋: " + records.count() + "건");
            return records.count();
        } catch (ProducerFencedException e) {
            throw e; // 이 생산자는 더 쓸 수 없다. 닫고 끝낸다.
        } catch (KafkaException | IllegalStateException e) {
            producer.abortTransaction();
            System.out.println("트랜잭션 취소: " + e.getMessage());
            rewind(records);
            return 0;
        }
    }

    // poll은 이미 다음 위치로 넘어갔으므로, 취소한 묶음의 첫 메시지로 되돌린다.
    private void rewind(ConsumerRecords<String, String> records) {
        for (TopicPartition tp : records.partitions()) {
            consumer.seek(tp, records.records(tp).get(0).offset());
        }
    }

    private void fail() {
        producer.flush(); // 앞에서 보낸 메시지가 브로커에 저장되게 한다.
        if (mode.equals("halt")) {
            System.out.println(failAt + " 처리 직전에 강제 종료합니다.");
            Runtime.getRuntime().halt(1);
        }
        String txId = failAt;
        failAt = ""; // 다음 시도에서는 성공하게 한다.
        throw new IllegalStateException(txId + " 처리 실패");
    }
}
