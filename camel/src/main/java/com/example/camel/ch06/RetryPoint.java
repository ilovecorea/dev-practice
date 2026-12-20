package com.example.camel.ch06;

import java.io.IOException;

import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;

/** 재시도가 어디서부터 다시 실행되는지 확인한다. */
public class RetryPoint {

    private static int failures;

    static class PointRoutes extends RouteBuilder {
        @Override
        public void configure() {
            errorHandler(defaultErrorHandler().maximumRedeliveries(2).redeliveryDelay(100));

            // 1. 실패한 단계(3)만 다시 실행된다.
            from("direct:step").routeId("step")
                .process(e -> System.out.println("  1단계 전문 만들기"))
                .process(e -> System.out.println("  2단계 기록 남기기"))
                .process(e -> send());

            // 2. 세 단계를 묶은 라우트 전체를 다시 실행한다.
            from("direct:whole").routeId("whole")
                .to("direct:unit");
            from("direct:unit").routeId("unit")
                .errorHandler(noErrorHandler())      // 예외를 호출한 라우트로 넘긴다.
                .process(e -> System.out.println("  1단계 전문 만들기"))
                .process(e -> System.out.println("  2단계 기록 남기기"))
                .process(e -> send());
        }
    }

    /** 두 번 실패하고 세 번째에 성공하는 호출 */
    static void send() throws IOException {
        if (failures++ < 2) {
            System.out.println("  3단계 보내기 실패");
            throw new IOException("전송 실패");
        }
        System.out.println("  3단계 보내기 성공");
    }

    public static void main(String[] args) throws Exception {
        CamelContext context = new DefaultCamelContext();
        context.addRoutes(new PointRoutes());
        context.start();
        ProducerTemplate template = context.createProducerTemplate();
        for (String endpoint : new String[] {"direct:step", "direct:whole"}) {
            failures = 0;
            System.out.println("[" + endpoint + "]");
            template.sendBody(endpoint, "이체");
        }
        context.stop();
    }
}
