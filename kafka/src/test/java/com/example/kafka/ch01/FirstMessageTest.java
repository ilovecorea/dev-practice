package com.example.kafka.ch01;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Collections;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.MockConsumer;
import org.apache.kafka.clients.consumer.OffsetResetStrategy;
import org.apache.kafka.clients.producer.MockProducer;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;

// 브로커 없이 생산자와 소비자 코드를 확인한다.
class FirstMessageTest {

    @Test
    void 생산자는_메시지_3건을_순서대로_보낸다() throws Exception {
        MockProducer<String, String> producer =
                new MockProducer<>(true, new StringSerializer(), new StringSerializer());

        FirstProducer.send(producer, 3);

        assertEquals(3, producer.history().size());
        assertEquals("java-1", producer.history().get(0).value());
        assertEquals("java-3", producer.history().get(2).value());
    }

    @Test
    void 소비자는_가져온_건수를_돌려준다() {
        TopicPartition tp = new TopicPartition(FirstConsumer.TOPIC, 0);
        MockConsumer<String, String> consumer = new MockConsumer<>(OffsetResetStrategy.EARLIEST);
        consumer.assign(Collections.singletonList(tp));
        consumer.updateBeginningOffsets(Collections.singletonMap(tp, 0L));
        consumer.addRecord(new ConsumerRecord<>(tp.topic(), 0, 0L, "key-1", "java-1"));

        assertEquals(1, FirstConsumer.pollOnce(consumer));
        assertEquals(0, FirstConsumer.pollOnce(consumer));
    }
}
