package com.example.camel.ch01;

import org.apache.camel.CamelContext;
import org.apache.camel.Endpoint;
import org.apache.camel.Route;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;

// CamelContext를 직접 만들고, 그 안에 무엇이 등록되는지 출력한다.
public class ContextDemo {

    public static void main(String[] args) throws Exception {
        try (CamelContext context = new DefaultCamelContext()) {
            System.out.println("시작 전 컴포넌트 = " + context.getComponentNames());
            context.addRoutes(new RouteBuilder() {
                @Override
                public void configure() {
                    from("timer:tick?period=500").routeId("timer-route").to("log:a");
                    from("timer:tock?period=500").routeId("other-route").to("log:a");
                }
            });
            context.start();                       // 기다리지 않고 바로 돌아온다

            System.out.println("시작 후 컴포넌트 = " + context.getComponentNames());
            for (Endpoint e : context.getEndpoints()) {
                System.out.println("엔드포인트 " + e.getEndpointUri()
                        + " -> " + e.getClass().getSimpleName());
            }
            for (Route r : context.getRoutes()) {
                System.out.println("라우트 " + r.getId() + " <- " + r.getEndpoint()
                        + " " + context.getRouteController().getRouteStatus(r.getId()));
            }
            Thread.sleep(1200);                    // 메시지가 두어 번 흐를 시간
        }                                          // close()가 라우트를 멈춘다
    }
}
