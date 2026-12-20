package com.example.camel.ch01;

import org.apache.camel.builder.RouteBuilder;

// 1초마다 메시지를 하나씩 만들어 로그로 남기는 첫 라우트
public class Main extends RouteBuilder {

    @Override
    public void configure() {
        from("timer:tick?period=1000")                          // 받는 곳
            .routeId("first-route")
            .setBody(simple("${exchangeProperty.CamelTimerCounter}번째 메시지"))
            .to("log:first");                                   // 보내는 곳
    }

    public static void main(String[] args) throws Exception {
        // 이름이 같은 Camel의 Main 클래스라서 패키지까지 적는다.
        org.apache.camel.main.Main main = new org.apache.camel.main.Main();
        main.configure().addRoutesBuilder(new Main());
        main.configure().setDurationMaxMessages(3);             // 3건을 처리하면 종료
        main.run(args);                                         // 종료할 때까지 기다린다
    }
}
