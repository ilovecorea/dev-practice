package com.example.camel.ch08;

import java.io.IOException;

import org.apache.camel.builder.RouteBuilder;

// 이체 요청을 원장 시스템에 보내고, 결과를 Kafka 토픽에 싣는다.
public class TransferRoute extends RouteBuilder {

    @Override
    public void configure() {
        // 통신 오류는 두 번 더 시도하고, 그래도 실패하면 파일로 보관한다
        onException(IOException.class)
            .maximumRedeliveries(2).redeliveryDelay(100)
            .handled(true)
            .to("file:build/ch08/failed").id("save-failed");

        from("direct:transfer").routeId("transfer")
            .validate(header("amount").isGreaterThan(0)).id("check-amount")
            .to("http://ledger.example.com:9181/transfer").id("call-ledger")
            .to("kafka:camel-transfer-result?brokers=localhost:9092").id("send-result");
    }
}
