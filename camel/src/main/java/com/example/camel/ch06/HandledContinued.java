package com.example.camel.ch06;

import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;

/** 같은 예외를 기본, handled, continued로 처리한 결과를 비교한다. */
public class HandledContinued {

    static class CompareRoutes extends RouteBuilder {
        @Override
        public void configure() {
            // 기본: onException의 단계를 실행한 뒤 호출한 쪽으로 예외를 던진다.
            from("direct:default").routeId("default")
                .onException(IllegalStateException.class)
                    .setBody(constant("대체 응답")).end()
                .process(e -> fail())
                .transform(body().append(" + 다음 단계"));

            // handled: 예외를 처리한 것으로 보고 라우트를 끝낸다.
            from("direct:handled").routeId("handled")
                .onException(IllegalStateException.class).handled(true)
                    .setBody(constant("대체 응답")).end()
                .process(e -> fail())
                .transform(body().append(" + 다음 단계"));

            // continued: 예외를 무시하고 실패한 단계의 다음 단계부터 이어서 실행한다.
            from("direct:continued").routeId("continued")
                .onException(IllegalStateException.class).continued(true)
                    .setBody(constant("대체 응답")).end()
                .process(e -> fail())
                .transform(body().append(" + 다음 단계"));
        }
    }

    static void fail() {
        throw new IllegalStateException("조회 실패");
    }

    public static void main(String[] args) throws Exception {
        CamelContext context = new DefaultCamelContext();
        context.addRoutes(new CompareRoutes());
        context.start();
        ProducerTemplate template = context.createProducerTemplate();
        for (String name : new String[] {"default", "handled", "continued"}) {
            String result;
            try {
                result = template.requestBody("direct:" + name, "요청", String.class);
            } catch (Exception e) {
                result = "예외 " + e.getCause();
            }
            System.out.println("[" + name + "] " + result);
        }
        context.stop();
    }
}
