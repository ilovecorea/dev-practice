package com.example.kafka.ch07;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ExecutionException;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.TopicDescription;
import org.apache.kafka.common.TopicPartitionInfo;

// 0.5초마다 토픽 상태를 조회해 달라진 파티션만 출력한다. Ctrl+C 로 끝낸다.
public class LeaderWatch {

    public static void main(String[] args) throws Exception {
        String topic = args.length > 0 ? args[0] : "ch07-orders";
        Properties props = new Properties();
        // 한 대가 멈춰도 접속할 수 있게 세 대를 모두 적는다
        props.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG,
                "localhost:29092,localhost:29093,localhost:29094");
        props.put(AdminClientConfig.REQUEST_TIMEOUT_MS_CONFIG, "3000");
        props.put(AdminClientConfig.DEFAULT_API_TIMEOUT_MS_CONFIG, "3000");
        Map<Integer, String> last = new HashMap<>();
        try (AdminClient admin = AdminClient.create(props)) {
            while (true) {
                try {
                    TopicDescription d = admin.describeTopics(Collections.singleton(topic))
                            .allTopicNames().get().get(topic);
                    for (TopicPartitionInfo p : d.partitions()) {
                        String now = PartitionStatus.describe(p, 2);
                        if (!now.equals(last.put(p.partition(), now))) {
                            print(now);
                        }
                    }
                } catch (ExecutionException e) {
                    print("조회 실패: " + e.getCause().getClass().getSimpleName());
                }
                Thread.sleep(500);
            }
        }
    }

    private static void print(String s) {
        System.out.println(LocalTime.now().truncatedTo(ChronoUnit.SECONDS) + " " + s);
    }
}
