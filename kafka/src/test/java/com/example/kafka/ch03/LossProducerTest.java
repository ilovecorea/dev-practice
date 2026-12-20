package com.example.kafka.ch03;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.TreeMap;
import org.apache.kafka.clients.producer.MockProducer;
import org.apache.kafka.common.errors.TimeoutException;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;

// 브로커 없이 전송 실패를 만들어 콜백이 성공과 실패를 구분하는지 확인한다.
class LossProducerTest {

    @Test
    void 콜백이_성공과_실패를_따로_센다() {
        // autoComplete=false: 응답을 테스트에서 직접 정한다.
        MockProducer<String, String> producer =
                new MockProducer<>(false, new StringSerializer(), new StringSerializer());
        LossProducer counter = new LossProducer();

        counter.send(producer, "t", 1);
        counter.send(producer, "t", 2);
        producer.completeNext();
        producer.errorNext(new TimeoutException("응답 없음"));

        assertEquals(1, counter.success.get());
        assertEquals(1, counter.failure.get());
    }

    @Test
    void 빠진_번호와_중복된_번호를_센다() {
        TreeMap<Integer, Integer> seen = new TreeMap<>();
        seen.put(1, 1);
        seen.put(3, 2);

        assertEquals("저장 3건, 유실 1건, 중복 1건", TopicCheck.summary(seen, 3));
    }
}
