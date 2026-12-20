package com.example.camel.ch06;

import java.net.ConnectException;

import org.apache.camel.CamelContext;
import org.apache.camel.Exchange;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.resilience4j.ResilienceProcessor;
import org.apache.camel.impl.DefaultCamelContext;

/** 실패가 이어지면 호출을 멈추고, 잠시 뒤 몇 건만 보내 회복했는지 확인한다. */
public class Breaker {

    static volatile boolean bankDown = true;
    static volatile int bankCalls;

    static class BreakerRoutes extends RouteBuilder {
        @Override
        public void configure() {
            from("direct:bank").routeId("bank")
                .circuitBreaker().id("bank-breaker")
                    .resilience4jConfiguration()
                        .slidingWindowSize(4)                       // 최근 4건으로 실패율을 계산한다.
                        .minimumNumberOfCalls(4)                    // 4건이 모여야 계산한다.
                        .failureRateThreshold(50)                   // 실패율이 50% 이상이면 연다.
                        .waitDurationInOpenState(2)                 // 2초 동안 호출을 막는다.
                        .permittedNumberOfCallsInHalfOpenState(2)   // 2건을 보내 회복했는지 본다.
                    .end()
                    .process(e -> callBank())
                    .setBody(constant("은행 응답"))
                .onFallback()
                    .process(Breaker::fallback)
                .end();
        }
    }

    static void fallback(Exchange e) {
        Exception cause = e.getProperty(Exchange.EXCEPTION_CAUGHT, Exception.class);
        e.getMessage().setBody("대체 응답("
                + (cause == null ? "호출하지 않음" : cause.getClass().getSimpleName()) + ")");
    }

    static void callBank() throws ConnectException {
        bankCalls++;
        if (bankDown) {
            throw new ConnectException("은행에 연결할 수 없음");
        }
    }

    public static void main(String[] args) throws Exception {
        CamelContext context = new DefaultCamelContext();
        context.addRoutes(new BreakerRoutes());
        context.start();
        ProducerTemplate template = context.createProducerTemplate();
        ResilienceProcessor breaker =
                context.getProcessor("bank-breaker", ResilienceProcessor.class);

        for (int i = 1; i <= 10; i++) {
            if (i == 7) {
                System.out.println("--- 은행이 회복되고 2.1초가 지남 ---");
                bankDown = false;
                Thread.sleep(2100);
            }
            Object reply = template.requestBody("direct:bank", "조회");
            System.out.printf("%2d번째: %s, 은행 호출 누계=%d, 상태=%s%n",
                    i, reply, bankCalls, breaker.getCircuitBreakerState());
        }
        context.stop();
    }
}
