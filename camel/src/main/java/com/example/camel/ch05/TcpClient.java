package com.example.camel.ch05;

import org.apache.camel.CamelContext;
import org.apache.camel.CamelExecutionException;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;

/** 모의 서버로 전문을 보내고, 정상 응답과 세 가지 실패를 확인한다. */
public class TcpClient {

    public static void main(String[] args) throws Exception {
        CamelContext context = new DefaultCamelContext();
        Codecs.bind(context);
        context.addRoutes(new RouteBuilder() {
            @Override
            public void configure() {
                String timeouts = "&connectTimeout=1000&requestTimeout=1000";
                from("direct:bank").routeId("to-bank")
                    .to("netty:tcp://127.0.0.1:9150?" + Codecs.OPTIONS + timeouts);
                from("direct:nobody").routeId("to-nobody")         // 아무도 듣지 않는 포트
                    .to("netty:tcp://127.0.0.1:9159?" + Codecs.OPTIONS + timeouts);
            }
        });
        context.start();

        ProducerTemplate template = context.createProducerTemplate();
        call(template, "direct:bank", "0001|BAL|잔액조회");
        call(template, "direct:bank", "0002|SLOW|이체");
        call(template, "direct:bank", "0003|CLOSE|이체");
        call(template, "direct:nobody", "0004|BAL|잔액조회");
        call(template, "direct:bank", "0005|BAL|잔액조회");        // 실패한 뒤에도 새 연결로 보낸다.
        context.stop();
    }

    static void call(ProducerTemplate template, String endpoint, String body) {
        long start = System.currentTimeMillis();
        String result;
        try {
            result = template.requestBody(endpoint, body, String.class);
        } catch (CamelExecutionException e) {
            result = e.getCause().toString();
        }
        System.out.printf("[결과] %s -> %s (%dms)%n", body, result,
                System.currentTimeMillis() - start);
    }
}
