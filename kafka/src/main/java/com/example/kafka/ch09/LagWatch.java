package com.example.kafka.ch09;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.ListOffsetsResult.ListOffsetsResultInfo;
import org.apache.kafka.clients.admin.OffsetSpec;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.TopicPartitionInfo;

// 5초마다 그룹의 지연을 확인한다. 인자: 그룹, 토픽, 확인할 횟수
public class LagWatch {

    public static void main(String[] args) throws Exception {
        String group = args[0];
        String topic = args[1];
        int count = Integer.parseInt(args[2]);
        Properties props = new Properties();
        props.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG,
                "localhost:49092,localhost:49093");
        long before = 0;
        try (AdminClient admin = AdminClient.create(props)) {
            for (int i = 0; i < count; i++) {
                Map<Integer, Long> lag = Lag.byPartition(
                        endOffsets(admin, topic), committed(admin, group));
                long total = lag.values().stream().mapToLong(v -> Math.max(0, v)).sum();
                int members = admin.describeConsumerGroups(Collections.singleton(group))
                        .all().get().get(group).members().size();
                System.out.println(LocalTime.now().truncatedTo(ChronoUnit.SECONDS)
                        + " 지연 " + total + " " + lag + " 소비자 " + members + "개 "
                        + Lag.trend(before, total, members));
                before = total;
                Thread.sleep(5000);
            }
        }
    }

    static Map<TopicPartition, Long> endOffsets(AdminClient admin, String topic)
            throws Exception {
        Map<TopicPartition, OffsetSpec> query = new HashMap<>();
        for (TopicPartitionInfo p : admin.describeTopics(Collections.singleton(topic))
                .allTopicNames().get().get(topic).partitions()) {
            query.put(new TopicPartition(topic, p.partition()), OffsetSpec.latest());
        }
        Map<TopicPartition, Long> end = new HashMap<>();
        for (Map.Entry<TopicPartition, ListOffsetsResultInfo> e
                : admin.listOffsets(query).all().get().entrySet()) {
            end.put(e.getKey(), e.getValue().offset());
        }
        return end;
    }

    static Map<TopicPartition, Long> committed(AdminClient admin, String group)
            throws Exception {
        Map<TopicPartition, Long> result = new HashMap<>();
        for (Map.Entry<TopicPartition, OffsetAndMetadata> e
                : admin.listConsumerGroupOffsets(group)
                        .partitionsToOffsetAndMetadata().get().entrySet()) {
            if (e.getValue() != null) {
                result.put(e.getKey(), e.getValue().offset());
            }
        }
        return result;
    }
}
