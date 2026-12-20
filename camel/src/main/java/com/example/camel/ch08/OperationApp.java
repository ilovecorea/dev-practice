package com.example.camel.ch08;

import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.main.Main;

// 운영 실습용 앱. 0.5초마다 주문을 만들고, 4건에 1건은 결제에 실패한다. Ctrl+C 로 끝낸다.
public class OperationApp {

    public static void main(String[] args) throws Exception {
        Main main = new Main();
        main.configure().withName("ops-app");          // JMX 이름에 쓰인다
        main.configure().withMessageHistory(true);     // 실패 로그에 지나온 단계를 모두 남긴다
        main.configure().withUseMdcLogging(true);      // 라우트 ID 등을 로그에 실을 수 있게 한다
        main.configure().addRoutesBuilder(new RouteBuilder() {
            @Override
            public void configure() {
                from("timer:order?period=500").routeId("order-in")
                    .setBody(exchangeProperty(Exchange.TIMER_COUNTER)).id("make-order")
                    .to("seda:pay").id("to-pay");

                from("seda:pay").routeId("pay")
                    .process(OperationApp::pay).id("call-pay");
            }
        });
        main.run();                                    // 종료 신호를 받을 때까지 기다린다
    }

    static void pay(Exchange e) {
        int no = e.getIn().getBody(Integer.class);
        if (no % 4 == 0) {
            throw new IllegalStateException("한도 초과 주문 " + no);
        }
    }
}
