package com.example.kafka.ch02;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ExecutionException;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.Config;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.admin.TopicDescription;
import org.apache.kafka.common.TopicPartitionInfo;
import org.apache.kafka.common.config.ConfigResource;
import org.apache.kafka.common.config.TopicConfig;
import org.apache.kafka.common.errors.TopicExistsException;

// 파티션이 1개인 토픽과 3개인 토픽을 만들고 조회한다.
public class TopicAdmin {
    public static void main(String[] args) throws Exception {
        Properties props = new Properties();
        props.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");

        try (AdminClient admin = AdminClient.create(props)) {
            // NewTopic(이름, 파티션 수, 복제본 수). 브로커가 1대이므로 복제본도 1개다.
            create(admin, new NewTopic("ch02-one", 1, (short) 1));
            create(admin, new NewTopic("ch02-three", 3, (short) 1)
                    .configs(Collections.singletonMap(TopicConfig.RETENTION_MS_CONFIG,
                            String.valueOf(3 * 24 * 60 * 60 * 1000L)))); // 3일
            describe(admin, Arrays.asList("ch02-one", "ch02-three"));
        }
    }

    private static void create(AdminClient admin, NewTopic topic) throws Exception {
        try {
            // createTopics() 는 비동기이므로 all().get() 으로 결과를 기다린다.
            admin.createTopics(Collections.singletonList(topic)).all().get();
            System.out.println("만듦 " + topic.name());
        } catch (ExecutionException e) {
            if (!(e.getCause() instanceof TopicExistsException)) {
                throw e;
            }
            System.out.println("이미 있음: " + e.getCause().getMessage());
        }
    }

    private static void describe(AdminClient admin, List<String> names) throws Exception {
        Map<String, TopicDescription> topics =
                admin.describeTopics(names).allTopicNames().get();
        for (String name : names) {
            for (TopicPartitionInfo p : topics.get(name).partitions()) {
                System.out.printf("%s-%d 리더=%d%n", name, p.partition(), p.leader().id());
            }
            ConfigResource res = new ConfigResource(ConfigResource.Type.TOPIC, name);
            Config config = admin.describeConfigs(Collections.singletonList(res))
                    .all().get().get(res);
            System.out.println("  retention.ms = "
                    + config.get(TopicConfig.RETENTION_MS_CONFIG).value());
        }
    }
}
