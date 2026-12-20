package com.example.camel.ch04;

import java.net.ConnectException;
import java.net.SocketTimeoutException;

import org.apache.camel.CamelContext;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.http.base.HttpOperationFailedException;
import org.apache.camel.impl.DefaultCamelContext;
import org.apache.http.conn.ConnectTimeoutException;

/** HTTP 요청을 받아 모의 서버를 호출하는 중계 라우트. 경로마다 설정이 다르다. */
public class HttpRelay {

    /** 인자: 모의 서버의 주소(생략하면 127.0.0.1) */
    public static void main(String[] args) throws Exception {
        String bankHost = args.length > 0 ? args[0] : "127.0.0.1";
        CamelContext context = new DefaultCamelContext();
        context.addRoutes(new RelayRoutes(9140, bankHost + ":9141"));
        context.start();
        System.out.println("중계 서버 시작: 9140 (Ctrl+C로 종료)");
        Thread.currentThread().join();
    }

    static class RelayRoutes extends RouteBuilder {
        private final String in;
        private final String bank;

        RelayRoutes(int port, String bankAddress) {
            this.in = "netty-http:http://127.0.0.1:" + port;
            this.bank = "http://" + bankAddress + "/balance";
        }

        @Override
        public void configure() {
            // 1. 아무 설정 없이 연결한 라우트
            from(in + "/naive").routeId("naive")
                .to(bank);

            // 2. 받은 요청의 URI 헤더를 무시하고 to에 적은 주소로 보낸다.
            from(in + "/bridge").routeId("bridge")
                .to(bank + "?bridgeEndpoint=true");

            // 3. 타임아웃을 정하고, 실패를 HTTP 응답으로 바꾸고, 내부 헤더를 지운다.
            from(in + "/safe?muteException=true").routeId("safe")
                // 연결 타임아웃도 원인이 SocketTimeoutException이므로 조건을 붙여 먼저 구분한다.
                .onException(SocketTimeoutException.class)
                    .onWhen(exchangeProperty(Exchange.EXCEPTION_CAUGHT)
                            .isInstanceOf(ConnectTimeoutException.class))
                    .handled(true)
                    .setHeader(Exchange.HTTP_RESPONSE_CODE, constant(503))
                    .setBody(constant("{\"error\":\"bank connect timeout\"}"))
                .end()
                .onException(SocketTimeoutException.class).handled(true)
                    .setHeader(Exchange.HTTP_RESPONSE_CODE, constant(504))
                    .setBody(constant("{\"error\":\"bank timeout\"}"))
                .end()
                .onException(ConnectException.class).handled(true)
                    .setHeader(Exchange.HTTP_RESPONSE_CODE, constant(503))
                    .setBody(constant("{\"error\":\"bank unreachable\"}"))
                .end()
                .onException(HttpOperationFailedException.class).handled(true)
                    .process(HttpRelay::copyBankError)
                .end()
                .removeHeaders("X-Internal-*")
                .to(bank + "?bridgeEndpoint=true"
                        + "&httpClient.connectTimeout=1000"
                        + "&httpClient.socketTimeout=2000");
        }
    }

    /** 4xx는 그대로 돌려주고, 5xx는 상대 시스템의 오류라는 뜻으로 502로 바꾼다. */
    static void copyBankError(Exchange exchange) {
        HttpOperationFailedException e =
                exchange.getProperty(Exchange.EXCEPTION_CAUGHT, HttpOperationFailedException.class);
        System.out.println("[중계] 은행 오류 " + e.getStatusCode() + ", 본문=" + e.getResponseBody());
        int status = e.getStatusCode() < 500 ? e.getStatusCode() : 502;
        exchange.getMessage().setHeader(Exchange.HTTP_RESPONSE_CODE, status);
        String body = status == 502 ? "{\"error\":\"bank error\"}" : e.getResponseBody();
        exchange.getMessage().setBody(body);
    }
}
