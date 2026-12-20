package com.example.kafka.ch08;

import java.time.Duration;
import java.util.Collections;
import java.util.Properties;
import java.util.concurrent.ExecutionException;
import org.apache.kafka.clients.CommonClientConfigs;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;

// 설정을 하나씩 잘못 바꿔 오류를 비교한다.
public class AuthErrors {

    interface Action {
        void run() throws Exception;
    }

    public static void main(String[] args) throws Exception {
        String store = SecureConfig.secrets().getProperty("STORE_PASSWORD");

        Properties wrongPassword = SecureConfig.client("order", "wrong",
                SecureConfig.WORK.resolve("truststore.p12"), store);
        check("1. 잘못된 비밀번호", () -> send(wrongPassword, "ch08-orders"));

        Properties noUser = SecureConfig.client("nobody", "wrong",
                SecureConfig.WORK.resolve("truststore.p12"), store);
        check("2. 없는 사용자", () -> send(noUser, "ch08-orders"));

        Properties otherCa = SecureConfig.client("order",
                SecureConfig.secrets().getProperty("ORDER_PASSWORD"),
                SecureConfig.WORK.resolve("other-truststore.p12"), store);
        check("3. 신뢰하지 않는 인증서", () -> send(otherCa, "ch08-orders"));

        Properties byIp = SecureConfig.forUser("order");
        byIp.put(CommonClientConfigs.BOOTSTRAP_SERVERS_CONFIG, "127.0.0.1:39092");
        check("4. 인증서에 없는 주소", () -> send(byIp, "ch08-orders"));

        Properties noTls = SecureConfig.forUser("order");
        noTls.put(CommonClientConfigs.SECURITY_PROTOCOL_CONFIG, "SASL_PLAINTEXT");
        check("5. TLS 없이 접속", () -> send(noTls, "ch08-orders"));

        check("6. 토픽 쓰기 권한 없음",
                () -> send(SecureConfig.forUser("order"), "ch08-payments"));
        check("7. 쓸 수 있는 토픽이 하나도 없음",
                () -> send(SecureConfig.forUser("report"), "ch08-orders"));
        check("8. 토픽 읽기 권한 없음",
                () -> receive(SecureConfig.forUser("order"), "order-app"));
        check("9. 그룹 권한 없음",
                () -> receive(SecureConfig.forUser("report"), "other-app"));
    }

    static void send(Properties props, String topic) throws Exception {
        props.put(ProducerConfig.MAX_BLOCK_MS_CONFIG, "5000");   // 기본값은 60초
        try (KafkaProducer<String, String> producer = new KafkaProducer<>(
                props, new StringSerializer(), new StringSerializer())) {
            producer.send(new ProducerRecord<>(topic, "test")).get();
        }
    }

    static void receive(Properties props, String group) {
        props.put(ConsumerConfig.GROUP_ID_CONFIG, group);
        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(
                props, new StringDeserializer(), new StringDeserializer())) {
            consumer.subscribe(Collections.singletonList("ch08-orders"));
            for (int i = 0; i < 10; i++) {
                consumer.poll(Duration.ofMillis(500));
            }
        }
    }

    static void check(String name, Action action) {
        System.out.println(name);
        try {
            action.run();
            System.out.println("  성공");
        } catch (Exception e) {
            Throwable t = e instanceof ExecutionException ? e.getCause() : e;
            System.out.println("  " + t.getClass().getSimpleName() + ": " + t.getMessage());
            for (Throwable c = t.getCause(); c != null; c = c.getCause()) {
                System.out.println("    원인 " + c.getClass().getSimpleName()
                        + ": " + c.getMessage());
            }
            System.out.println("  -> " + ErrorKind.of(t));
        }
    }
}
