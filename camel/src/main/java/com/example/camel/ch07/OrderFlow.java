package com.example.camel.ch07;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.apache.camel.CamelContext;
import org.apache.camel.Exchange;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.kafka.KafkaConstants;
import org.apache.camel.impl.DefaultCamelContext;
import org.apache.kafka.clients.producer.RecordMetadata;

// camel-order 토픽으로 주문 4건을 보내고, 같은 앱의 다른 라우트로 받는다.
public class OrderFlow {

    static final String TOPIC = "kafka:camel-order?brokers=localhost:9092";

    public static void main(String[] args) throws Exception {
        CountDownLatch received = new CountDownLatch(4);

        CamelContext context = new DefaultCamelContext();
        context.addRoutes(new RouteBuilder() {
            @Override
            public void configure() {
                from("direct:send").routeId("order-send")
                    .to(TOPIC + "&requestRequiredAcks=all&retries=3")
                    .process(OrderFlow::printMetadata);

                // earliest: 커밋한 오프셋이 없는 그룹은 토픽의 처음부터 읽는다(기본값은 latest)
                from(TOPIC + "&groupId=order-app&autoOffsetReset=earliest").routeId("order-receive")
                    .process(OrderFlow::printRecord)
                    .process(e -> received.countDown());
            }
        });
        context.start();

        ProducerTemplate template = context.createProducerTemplate();
        String[][] orders = {{"C-01", "커피"}, {"C-03", "녹차"}, {"C-01", "케이크"}, {"C-03", "쿠키"}};
        for (String[] order : orders) {
            template.send("direct:send", e -> {
                e.getIn().setHeader(KafkaConstants.KEY, order[0]);   // 메시지 키
                e.getIn().setHeader("channel", "WEB");               // Kafka 레코드 헤더로 실린다
                e.getIn().setBody(order[1]);
            });
        }

        received.await(30, TimeUnit.SECONDS);
        context.stop();
    }

    // 보내고 나면 어느 파티션의 몇 번 오프셋에 저장됐는지 헤더에 담긴다.
    static void printMetadata(Exchange e) {
        List<?> list = e.getMessage().getHeader(KafkaConstants.KAFKA_RECORDMETA, List.class);
        RecordMetadata meta = (RecordMetadata) list.get(0);
        System.out.printf("보냄 partition=%d offset=%d body=%s%n",
                meta.partition(), meta.offset(), e.getMessage().getBody());
    }

    static void printRecord(Exchange e) {
        System.out.printf("받음 partition=%s offset=%s key=%s channel=%s(%s) body=%s%n",
                e.getIn().getHeader(KafkaConstants.PARTITION),
                e.getIn().getHeader(KafkaConstants.OFFSET),
                e.getIn().getHeader(KafkaConstants.KEY),
                e.getIn().getHeader("channel", String.class),         // String 으로 변환해 읽는다
                e.getIn().getHeader("channel").getClass().getSimpleName(),
                e.getIn().getBody());
    }
}
