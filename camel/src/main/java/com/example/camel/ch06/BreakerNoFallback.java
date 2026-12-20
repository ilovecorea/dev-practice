package com.example.camel.ch06;

import java.net.ConnectException;

import org.apache.camel.CamelContext;
import org.apache.camel.Exchange;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;

/** onFallback이 없으면 서킷 브레이커가 열린 동안 예외가 발생하지 않고 요청 본문이 그대로 돌아온다. */
public class BreakerNoFallback {

    public static void main(String[] args) throws Exception {
        CamelContext context = new DefaultCamelContext();
        context.addRoutes(new RouteBuilder() {
            @Override
            public void configure() {
                from("direct:bad").routeId("bad")
                    .circuitBreaker()
                        .resilience4jConfiguration()
                            .slidingWindowSize(2).minimumNumberOfCalls(2).end()
                        .process(e -> {
                            throw new ConnectException("연결 실패");
                        })
                    .end();

                // 고친 라우트: 서킷 브레이커가 열려 호출하지 않았으면 예외를 던져 실패를 알린다.
                from("direct:good").routeId("good")
                    .circuitBreaker()
                        .resilience4jConfiguration()
                            .slidingWindowSize(2).minimumNumberOfCalls(2).end()
                        .process(e -> {
                            throw new ConnectException("연결 실패");
                        })
                    .onFallback()
                        .process(e -> {
                            Exception cause =
                                    e.getProperty(Exchange.EXCEPTION_CAUGHT, Exception.class);
                            throw cause != null ? cause
                                    : new IllegalStateException("서킷 브레이커가 열려 호출하지 않음");
                        })
                    .end();
            }
        });
        context.start();
        ProducerTemplate template = context.createProducerTemplate();
        for (String endpoint : new String[] {"direct:bad", "direct:good"}) {
            for (int i = 1; i <= 3; i++) {
                String result;
                try {
                    result = "성공, 응답=" + template.requestBody(endpoint, "요청 본문");
                } catch (Exception e) {
                    result = "예외 " + e.getCause();
                }
                System.out.println("[" + endpoint + " " + i + "] " + result);
            }
        }
        context.stop();
    }
}
