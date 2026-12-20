package com.example.camel.ch05;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.ServerSocket;
import java.util.concurrent.Future;

import io.netty.handler.timeout.ReadTimeoutException;
import org.apache.camel.CamelContext;
import org.apache.camel.CamelExecutionException;
import org.apache.camel.ExchangeTimedOutException;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.impl.DefaultCamelContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NettyTcpTest {

    private final CamelContext context = new DefaultCamelContext();
    private ProducerTemplate template;
    private String uri;

    @BeforeEach
    void start() throws Exception {
        int port;
        try (ServerSocket socket = new ServerSocket(0)) {
            port = socket.getLocalPort();
        }
        uri = "netty:tcp://127.0.0.1:" + port + "?" + Codecs.OPTIONS;
        Codecs.bind(context);
        TranNoCorrelation correlation = new TranNoCorrelation();
        correlation.setTimeout(1000);
        context.getRegistry().bind("tranNo", correlation);
        context.addRoutes(new TcpServer.ServerRoutes(port));
        context.start();
        template = context.createProducerTemplate();
    }

    @AfterEach
    void stop() {
        context.stop();
    }

    @Test
    void 응답이_늦으면_타임아웃이_발생한다() {
        assertEquals("1|OK|조회 처리 완료",
                template.requestBody(uri + "&requestTimeout=500", "1|BAL|조회"));
        CamelExecutionException e = assertThrows(CamelExecutionException.class,
                () -> template.requestBody(uri + "&requestTimeout=500", "2|SLOW|이체"));
        assertTrue(e.getCause() instanceof ReadTimeoutException);
    }

    @Test
    void 거래번호로_짝을_맞춘다() throws Exception {
        String shared = uri + "&producerPoolEnabled=false&correlationManager=#tranNo";
        Future<Object> slow = template.asyncRequestBody(shared, "1|SLOW|이체");
        Thread.sleep(100);
        assertEquals("2|OK|조회 처리 완료", template.requestBody(shared, "2|BAL|조회"));
        Exception e = assertThrows(Exception.class, slow::get);      // 1초 뒤 만료된다.
        assertTrue(e.getCause().getCause() instanceof ExchangeTimedOutException);
    }
}
