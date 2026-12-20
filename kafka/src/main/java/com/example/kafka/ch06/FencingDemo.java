package com.example.kafka.ch06;

import java.util.HashMap;
import java.util.Map;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;

// 같은 transactional.id를 쓰는 두 번째 생산자가 첫 번째 생산자를 막는지 확인한다.
public class FencingDemo {
    public static void main(String[] args) {
        try (KafkaProducer<String, String> first = create();
             KafkaProducer<String, String> second = create()) {
            first.initTransactions();
            first.beginTransaction();
            first.send(new ProducerRecord<>("ch06-fence", "첫 번째 생산자"));
            first.flush();

            second.initTransactions(); // 첫 번째 생산자의 트랜잭션을 취소하고 새 번호(epoch)를 받는다.
            second.beginTransaction();
            second.send(new ProducerRecord<>("ch06-fence", "두 번째 생산자"));
            second.commitTransaction();
            System.out.println("두 번째 생산자: 커밋 성공");
            try {
                first.commitTransaction();
            } catch (Exception e) {
                System.out.println("첫 번째 생산자: " + e);
            }
            try {
                first.abortTransaction();
            } catch (Exception e) {
                System.out.println("취소도 실패: " + e);
            }
        }
    }

    static KafkaProducer<String, String> create() {
        Map<String, Object> props = new HashMap<>();
        props.put("bootstrap.servers", "localhost:9092");
        props.put("transactional.id", "ch06-fence-1");
        return new KafkaProducer<>(props, new StringSerializer(), new StringSerializer());
    }
}
