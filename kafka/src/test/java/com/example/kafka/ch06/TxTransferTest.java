package com.example.kafka.ch06;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.MockConsumer;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.clients.consumer.OffsetResetStrategy;
import org.apache.kafka.clients.producer.MockProducer;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;

// 브로커 없이 취소한 뒤 다시 처리하는 흐름을 확인한다.
class TxTransferTest {
    private static final TopicPartition IN = new TopicPartition("ch06-in", 0);

    @Test
    void 취소하면_보낸_메시지가_남지_않고_다시_처리한다() {
        MockProducer<String, String> producer =
            new MockProducer<>(true, new StringSerializer(), new StringSerializer());
        producer.initTransactions();
        MockConsumer<String, String> consumer = new MockConsumer<>(OffsetResetStrategy.EARLIEST);
        consumer.assign(Collections.singleton(IN));
        consumer.updateBeginningOffsets(Collections.singletonMap(IN, 0L));
        TxTransfer target = new TxTransfer(consumer, producer, "error", "T2");

        addRecords(consumer);
        assertEquals(0, target.runOnce());
        assertTrue(producer.transactionAborted());
        assertTrue(producer.history().isEmpty());
        assertEquals(0, consumer.position(IN)); // 처음 위치로 되돌아갔다.

        addRecords(consumer);
        assertEquals(2, target.runOnce());
        assertTrue(producer.transactionCommitted());
        assertEquals(2, producer.history().size());
        OffsetAndMetadata saved = producer.consumerGroupOffsetsHistory().get(0)
            .values().iterator().next().get(IN);
        assertEquals(2, saved.offset());
        assertFalse(producer.transactionInFlight());
    }

    private static void addRecords(MockConsumer<String, String> consumer) {
        consumer.addRecord(new ConsumerRecord<>("ch06-in", 0, 0, "T1", "1000"));
        consumer.addRecord(new ConsumerRecord<>("ch06-in", 0, 1, "T2", "2000"));
    }
}
