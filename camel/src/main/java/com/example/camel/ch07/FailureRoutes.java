package com.example.camel.ch07;

import org.apache.camel.CamelContext;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.kafka.KafkaConstants;
import org.apache.camel.impl.DefaultCamelContext;

// TX-03 은 처리할 때마다 예외가 난다. 사용법: FailureRoutes <skip|break|dlt>
public class FailureRoutes {

    static final String BROKER = "brokers=localhost:9092";

    public static void main(String[] args) throws Exception {
        String mode = args[0];
        String uri = "kafka:camel-fail?" + BROKER + "&autoOffsetReset=earliest&groupId=fail-" + mode
                + ("break".equals(mode) ? "&breakOnFirstError=true" : "");

        CamelContext context = new DefaultCamelContext();
        context.addRoutes(new RouteBuilder() {
            @Override
            public void configure() {
                if ("dlt".equals(mode)) {
                    // 2번 더 시도하고, 그래도 실패하면 원인을 헤더에 담아 실패 토픽으로 보낸다
                    errorHandler(deadLetterChannel("kafka:camel-fail-dlt?" + BROKER
                            + "&requestRequiredAcks=all&retries=3")
                        .maximumRedeliveries(2).redeliveryDelay(200)
                        .onPrepareFailure(FailureRoutes::addReason));
                }
                from(uri).routeId("fail-" + mode).process(FailureRoutes::pay);
            }
        });
        context.start();
        Thread.sleep(8_000);
        context.stop();
    }

    static void pay(Exchange e) {
        String txId = e.getIn().getHeader("txId", String.class);
        System.out.println("처리 " + txId);
        if ("TX-03".equals(txId)) {
            throw new IllegalStateException("계좌 없음 " + txId);
        }
    }

    static void addReason(Exchange e) {
        Exception cause = e.getProperty(Exchange.EXCEPTION_CAUGHT, Exception.class);
        e.getIn().setHeader("reason", cause.getMessage());
        e.getIn().setHeader("source", e.getIn().getHeader(KafkaConstants.TOPIC)
                + "/" + e.getIn().getHeader(KafkaConstants.PARTITION)
                + "/" + e.getIn().getHeader(KafkaConstants.OFFSET));
    }
}
