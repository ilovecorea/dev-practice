package com.example.camel.ch05;

import org.apache.camel.CamelContext;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.netty.NettyConstants;
import org.apache.camel.impl.DefaultCamelContext;

/** 전문을 받아 응답하는 모의 서버. 전문은 "거래번호|종류|내용" 꼴의 문자열이다. */
public class TcpServer {

    public static void main(String[] args) throws Exception {
        CamelContext context = new DefaultCamelContext();
        Codecs.bind(context);
        context.addRoutes(new ServerRoutes(9150));
        context.start();
        System.out.println("TCP 서버 시작: 9150 (Ctrl+C로 종료)");
        Thread.currentThread().join();
    }

    static class ServerRoutes extends RouteBuilder {
        private final int port;

        ServerRoutes(int port) {
            this.port = port;
        }

        @Override
        public void configure() {
            from("netty:tcp://127.0.0.1:" + port + "?" + Codecs.OPTIONS).routeId("tcp-server")
                .threads(10)                     // 같은 연결의 전문도 여러 스레드에서 처리한다.
                .process(TcpServer::reply);
        }
    }

    static void reply(Exchange e) throws Exception {
        String[] f = e.getIn().getBody(String.class).split("\\|");
        System.out.println("[서버] 요청 " + String.join("|", f));
        if (f[1].equals("SLOW")) {
            Thread.sleep(3000);                  // 응답이 늦는 거래
        }
        if (f[1].equals("CLOSE")) {              // 응답 없이 연결을 끊는 거래
            e.getMessage().setBody(null);
            e.getMessage().setHeader(NettyConstants.NETTY_CLOSE_CHANNEL_WHEN_COMPLETE, true);
            return;
        }
        e.getMessage().setBody(f[0] + "|OK|" + f[2] + " 처리 완료");
    }
}
