package com.example.camel.ch07;

import org.apache.camel.CamelContext;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.kafka.KafkaConstants;
import org.apache.camel.component.kafka.KafkaManualCommit;
import org.apache.camel.impl.DefaultCamelContext;

// 출금 요청을 받아 장부에 적는다. 사용법: PayConsumer <auto|manual> <강제 종료 위치|none>
public class PayConsumer {

    public static void main(String[] args) throws Exception {
        boolean manual = "manual".equals(args[0]);
        Ledger ledger = new Ledger("pay-" + args[0], args[1]);

        String uri = "kafka:camel-pay?brokers=localhost:9092&autoOffsetReset=earliest"
                + "&groupId=pay-" + args[0]
                // 수동 커밋은 두 옵션을 함께 지정한다
                + (manual ? "&autoCommitEnable=false&allowManualCommit=true" : "");

        CamelContext context = new DefaultCamelContext();
        context.addRoutes(new RouteBuilder() {
            @Override
            public void configure() {
                from(uri).routeId("pay")
                    .process(ledger::pay)
                    .process(e -> {
                        KafkaManualCommit commit = e.getIn()
                                .getHeader(KafkaConstants.MANUAL_COMMIT, KafkaManualCommit.class);
                        if (commit != null) {       // 자동 커밋이면 이 헤더가 없다
                            commit.commit();        // 이 메시지까지 처리했다고 브로커에 기록한다
                        }
                    });
            }
        });
        context.start();
        Thread.sleep(20_000);                       // 20초 동안 받고 끝낸다
        context.stop();
        ledger.report();
    }
}
