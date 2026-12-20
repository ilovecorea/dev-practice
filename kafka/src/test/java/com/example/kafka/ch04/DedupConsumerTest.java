package com.example.kafka.ch04;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.MockConsumer;
import org.apache.kafka.clients.consumer.OffsetResetStrategy;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// 브로커 없이 MockConsumer로 중복 제거와 종료를 확인한다.
class DedupConsumerTest {
    private static final TopicPartition TP = new TopicPartition("t", 0);

    @TempDir
    Path dir;

    @Test
    void 같은_거래번호는_한_번만_처리한다() throws Exception {
        MockConsumer<String, String> consumer = new MockConsumer<>(OffsetResetStrategy.EARLIEST);
        consumer.schedulePollTask(() -> {
            consumer.rebalance(Collections.singleton(TP));
            consumer.updateBeginningOffsets(Collections.singletonMap(TP, 0L));
            consumer.addRecord(new ConsumerRecord<>("t", 0, 0, "T1", "1000"));
            consumer.addRecord(new ConsumerRecord<>("t", 0, 1, "T1", "1000"));
            consumer.addRecord(new ConsumerRecord<>("t", 0, 2, "T2", "2000"));
        });
        consumer.schedulePollTask(consumer::wakeup);

        Path ledger = dir.resolve("ledger.txt");
        DedupConsumer target = new DedupConsumer(consumer, ledger);
        target.run("t");

        assertEquals(3000, target.total());
        assertEquals(2, Files.readAllLines(ledger).size());
        assertTrue(consumer.closed());
    }
}
