package com.example.camel.ch02;

import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;

// 같은 라우트를 InOnly와 InOut으로 호출해 응답을 기다리는지 비교한다.
public class PatternDemo {

    public static void main(String[] args) throws Exception {
        try (CamelContext context = new DefaultCamelContext()) {
            context.addRoutes(new RouteBuilder() {
                @Override
                public void configure() {
                    // seda: 메모리 큐에 넣고 다른 스레드가 처리한다
                    from("seda:work").routeId("work")
                        .process(e -> Thread.sleep(500))
                        .setBody(simple("${body} 완료"))
                        .log("${exchange.pattern} ${body}");
                }
            });
            context.start();
            ProducerTemplate template = context.createProducerTemplate();

            long t = System.currentTimeMillis();
            template.sendBody("seda:work", "입금 통지");                  // InOnly
            System.out.println("sendBody    반환값 없음, "
                    + (System.currentTimeMillis() - t) + "ms");

            Thread.sleep(2500);                       // 앞 메시지가 끝나기를 기다린다

            t = System.currentTimeMillis();
            Object reply = template.requestBody("seda:work", "잔액 조회"); // InOut
            System.out.println("requestBody 반환값 = " + reply + ", "
                    + (System.currentTimeMillis() - t) + "ms");
        }
    }
}
