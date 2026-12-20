package com.example.camel.ch02;

import org.apache.camel.CamelContext;
import org.apache.camel.Exchange;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;

// 본문, 헤더, 속성이 라우트를 지나며 어떻게 바뀌는지 단계마다 출력한다.
public class ExchangeDemo {

    static void show(String step, Exchange e) {
        System.out.printf("%-8s 본문=%s 헤더=%s 속성 startedBy=%s 패턴=%s%n",
                step, e.getMessage().getBody(), e.getMessage().getHeaders(),
                e.getProperty("startedBy"), e.getPattern());
    }

    public static void main(String[] args) throws Exception {
        try (CamelContext context = new DefaultCamelContext()) {
            context.addRoutes(new RouteBuilder() {
                @Override
                public void configure() {
                    from("direct:in")
                        .process(e -> show("받은 직후", e))
                        .setProperty("startedBy", constant("channel"))  // 라우트 안에서만 쓰는 값
                        .setHeader("txCode", constant("D100"))          // 메시지와 함께 가는 값
                        .setBody(simple("${header.txCode}:${body}"))
                        .process(e -> show("설정 후", e))
                        .to("direct:next")
                        .process(e -> show("돌아온 뒤", e));

                    from("direct:next")
                        .removeHeader("txCode")
                        .setBody(constant("OK"))
                        .process(e -> show("다음 라우트", e));
                }
            });
            context.start();
            ProducerTemplate template = context.createProducerTemplate();
            Object reply = template.requestBodyAndHeader("direct:in", "1000", "channel", "MOBILE");
            System.out.println("응답 = " + reply);
        }
    }
}
