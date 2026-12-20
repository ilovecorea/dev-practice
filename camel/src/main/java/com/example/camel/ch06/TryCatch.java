package com.example.camel.ch06;

import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;

/** 라우트의 일부분에서만 예외를 처리한다. */
public class TryCatch {

    static class FeeRoutes extends RouteBuilder {
        @Override
        public void configure() {
            // 라우트 전체에는 재시도 두 번을 설정했다.
            errorHandler(defaultErrorHandler().maximumRedeliveries(2).redeliveryDelay(100));

            from("direct:fee").routeId("fee")
                .doTry()
                    .process(e -> {
                        System.out.println("[수수료 조회] 실행");
                        throw new IllegalStateException("수수료 시스템 오류");
                    })
                .doCatch(IllegalStateException.class)
                    .setHeader("fee", constant(500))          // 조회하지 못하면 기본 수수료를 쓴다.
                    .process(e -> System.out.println("[doCatch] 기본 수수료 사용"))
                .doFinally()
                    .process(e -> System.out.println("[doFinally] 항상 실행"))
                .end()
                .setBody(simple("이체 ${body}, 수수료 ${header.fee}"));
        }
    }

    public static void main(String[] args) throws Exception {
        CamelContext context = new DefaultCamelContext();
        context.addRoutes(new FeeRoutes());
        context.start();
        ProducerTemplate template = context.createProducerTemplate();
        System.out.println("[결과] " + template.requestBody("direct:fee", 10_000));
        context.stop();
    }
}
