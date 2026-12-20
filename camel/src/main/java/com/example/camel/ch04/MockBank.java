package com.example.camel.ch04;

import org.apache.camel.CamelContext;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;

/** 호출을 받는 쪽 역할을 하는 모의 서버. 계좌번호에 따라 정상, 404, 500, 지연을 흉내 낸다. */
public class MockBank {

    public static void main(String[] args) throws Exception {
        CamelContext context = new DefaultCamelContext();
        context.addRoutes(new BankRoutes(9141));
        context.start();
        System.out.println("모의 서버 시작: 9141 (Ctrl+C로 종료)");
        Thread.currentThread().join();
    }

    static class BankRoutes extends RouteBuilder {
        private final int port;

        BankRoutes(int port) {
            this.port = port;
        }

        @Override
        public void configure() {
            from("netty-http:http://127.0.0.1:" + port + "/balance").routeId("bank-balance")
                // 어떤 헤더가 넘어왔는지 보려고 출력한다.
                .process(e -> System.out.println("[은행] 쿼리="
                        + e.getIn().getHeader(Exchange.HTTP_QUERY)
                        + ", X-Internal-User=" + e.getIn().getHeader("X-Internal-User")))
                .choice()
                    .when(header("account").isEqualTo("404"))
                        .setHeader(Exchange.HTTP_RESPONSE_CODE, constant(404))
                        .setBody(constant("{\"error\":\"no account\"}"))
                    .when(header("account").isEqualTo("500"))
                        .setHeader(Exchange.HTTP_RESPONSE_CODE, constant(500))
                        .setBody(constant("{\"error\":\"db down\"}"))
                    .when(header("account").isEqualTo("slow"))
                        .delay(5000).syncDelayed()
                        .setBody(constant("{\"balance\":1000}")).endChoice()
                    .otherwise()
                        .setBody(constant("{\"balance\":50000}"))
                .end()
                .setHeader(Exchange.CONTENT_TYPE, constant("application/json"));
        }
    }
}
