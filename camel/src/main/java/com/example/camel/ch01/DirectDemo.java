package com.example.camel.ch01;

import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;

// 공통 처리를 direct 라우트로 나누고, Java 코드에서 라우트를 호출한다.
public class DirectDemo {

    static class Routes extends RouteBuilder {
        @Override
        public void configure() {
            from("direct:deposit").routeId("deposit")
                .setBody(simple("입금 ${body}"))
                .to("direct:audit")
                .setBody(simple("${body} 처리 완료"));

            from("direct:withdraw").routeId("withdraw")
                .setBody(simple("출금 ${body}"))
                .to("direct:audit")
                .setBody(simple("${body} 처리 완료"));

            // 두 라우트가 함께 쓰는 공통 라우트
            from("direct:audit").routeId("audit")
                .log("거래 기록: ${body}");
        }
    }

    public static void main(String[] args) throws Exception {
        try (CamelContext context = new DefaultCamelContext()) {
            context.addRoutes(new Routes());
            context.start();

            ProducerTemplate template = context.createProducerTemplate();
            String a = template.requestBody("direct:deposit", "1000원", String.class);
            String b = template.requestBody("direct:withdraw", "500원", String.class);
            System.out.println("응답 = " + a);
            System.out.println("응답 = " + b);

            // 받는 라우트가 없는 direct 엔드포인트로 보내면 기다리다가 실패한다.
            long start = System.currentTimeMillis();
            try {
                template.requestBody("direct:transfer", "300원");
            } catch (Exception e) {
                System.out.println((System.currentTimeMillis() - start) + "ms 뒤 "
                        + e.getCause());
            }
        }
    }
}
