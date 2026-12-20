package com.example.camel.ch07;

import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.component.kafka.KafkaConstants;
import org.apache.camel.impl.DefaultCamelContext;

// 출금 요청을 보낸다. 사용법: PaySender <토픽> <건수>
public class PaySender {

    public static void main(String[] args) throws Exception {
        String topic = args[0];
        String uri = "kafka:" + topic + "?brokers=localhost:9092&requestRequiredAcks=all&retries=3";
        int count = Integer.parseInt(args[1]);

        CamelContext context = new DefaultCamelContext();
        context.start();
        ProducerTemplate template = context.createProducerTemplate();
        for (int i = 1; i <= count; i++) {
            String txId = String.format("TX-%02d", i);               // 업무에서 정한 거래 번호
            template.send(uri, e -> {
                e.getIn().setHeader(KafkaConstants.KEY, "110-001");
                e.getIn().setHeader("txId", txId);
                e.getIn().setBody("출금 1000원");
            });
        }
        context.stop();
        System.out.println(topic + " 토픽에 " + count + "건 보냄");
    }
}
