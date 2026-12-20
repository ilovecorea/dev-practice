package com.example.kafka.ch02;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

// 브로커 없이 키와 파티션의 관계를 확인한다.
class PartitionForTest {

    @Test
    void 파티션_수가_같으면_같은_키는_같은_파티션이다() {
        assertEquals(ExpandPartition.partitionFor("110-002", 3),
                ExpandPartition.partitionFor("110-002", 3));
    }

    @Test
    void 파티션_수가_바뀌면_같은_키의_파티션도_바뀔_수_있다() {
        assertNotEquals(ExpandPartition.partitionFor("110-001", 3),
                ExpandPartition.partitionFor("110-001", 6));
    }
}
