package com.example.camel.ch08;

import java.util.concurrent.TimeUnit;

import org.apache.camel.CamelContext;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;

// 앱 안에서 RouteController 로 라우트 하나만 중지하고 다시 시작한다.
public class RouteControl {

    public static void main(String[] args) throws Exception {
        CamelContext context = new DefaultCamelContext();
        context.addRoutes(new RouteBuilder() {
            @Override
            public void configure() {
                from("seda:pay").routeId("pay")
                    .process(e -> System.out.println("결제 " + e.getIn().getBody()));
                // autoStartup(false): 컨텍스트가 시작돼도 이 라우트는 시작하지 않는다
                from("timer:settle?period=1000").routeId("settle").autoStartup(false)
                    .process(e -> System.out.println("정산"));
            }
        });
        context.start();
        print(context, "시작 직후");

        context.getRouteController().stopRoute("pay", 5, TimeUnit.SECONDS);
        print(context, "pay 중지");
        context.createProducerTemplate().sendBody("seda:pay", "주문 1");   // 큐에 쌓인다
        System.out.println("주문 1 보냄");

        context.getRouteController().startRoute("pay");
        print(context, "pay 시작");
        Thread.sleep(500);
        context.stop();
    }

    static void print(CamelContext context, String when) {
        System.out.println(when + ": pay=" + context.getRouteController().getRouteStatus("pay")
                + ", settle=" + context.getRouteController().getRouteStatus("settle"));
    }
}
