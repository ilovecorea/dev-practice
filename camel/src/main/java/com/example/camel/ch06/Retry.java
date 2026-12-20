package com.example.camel.ch06;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.ConnectException;

import org.apache.camel.CamelContext;
import org.apache.camel.Exchange;
import org.apache.camel.LoggingLevel;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;

/** 예외 종류마다 재시도 횟수와 간격을 다르게 설정한다. */
public class Retry {

    /** 잔액 부족처럼 다시 보내도 결과가 같은 업무 오류 */
    static class BusinessException extends Exception {
        BusinessException(String message) {
            super(message);
        }
    }

    static class RetryRoutes extends RouteBuilder {
        @Override
        public void configure() {
            // 연결 실패: 0.2초, 0.4초, 0.8초 간격으로 세 번 다시 시도한다.
            onException(ConnectException.class)
                .maximumRedeliveries(3)
                .redeliveryDelay(200)
                .useExponentialBackOff().backOffMultiplier(2)
                .retryAttemptedLogLevel(LoggingLevel.WARN);
            // 그 밖의 입출력 오류: 0.1초 뒤 한 번만 다시 시도한다.
            onException(IOException.class)
                .maximumRedeliveries(1).redeliveryDelay(100);
            // 업무 오류: 다시 시도하지 않고 거절 응답을 만든다.
            onException(BusinessException.class)
                .maximumRedeliveries(0)
                .handled(true)
                .setBody(simple("거절: ${exception.message}"));

            from("direct:pay").routeId("pay")
                .process(Retry::callBank);
        }
    }

    public static void main(String[] args) throws Exception {
        CamelContext context = new DefaultCamelContext();
        context.addRoutes(new RetryRoutes());
        context.start();
        ProducerTemplate template = context.createProducerTemplate();
        for (String type : new String[] {"connect", "file", "business"}) {
            start = System.currentTimeMillis();
            try {
                System.out.println("[결과] " + template.requestBody("direct:pay", type));
            } catch (Exception e) {
                System.out.println("[결과] 실패 " + e.getCause());
            }
        }
        context.stop();
    }

    private static long start;

    /** 본문에 적힌 종류의 예외를 던지는 가짜 은행 호출 */
    static void callBank(Exchange e) throws Exception {
        String type = e.getIn().getBody(String.class);
        System.out.printf("[호출] %s, 재시도 %s회째, %dms%n", type,
                e.getIn().getHeader(Exchange.REDELIVERY_COUNTER, 0, Integer.class),
                System.currentTimeMillis() - start);
        switch (type) {
            case "connect": throw new ConnectException("은행에 연결할 수 없음");
            case "file":    throw new FileNotFoundException("설정 파일 없음");
            default:        throw new BusinessException("잔액 부족");
        }
    }
}
