package com.example.camel.ch03;

import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;

// 본문 앞 4글자(거래 코드)에 따라 다른 라우트로 보낸다.
public class ChoiceDemo {

    static class Routes extends RouteBuilder {
        @Override
        public void configure() {
            from("direct:tx").routeId("tx")
                .setHeader("txCode", simple("${body.substring(0, 4)}"))
                .choice()
                    .when(header("txCode").isEqualTo("D100"))
                        .to("direct:deposit")
                    .when(simple("${header.txCode} in 'W100,W200'"))   // 여러 값 가운데 하나
                        .to("direct:withdraw")
                    .otherwise()                                       // 빠뜨리면 그냥 지나간다
                        .setBody(simple("거래 코드 오류 ${header.txCode}"))
                .end()
                // 조건에 맞는 메시지만 filter 안의 단계를 거친다
                .filter(simple("${body} contains '오류'"))
                    .log("확인 필요: ${body}")
                .end();

            from("direct:deposit").setBody(simple("입금 처리 ${body}"));
            from("direct:withdraw").setBody(simple("출금 처리 ${body}"));
        }
    }

    public static void main(String[] args) throws Exception {
        try (CamelContext context = new DefaultCamelContext()) {
            context.addRoutes(new Routes());
            context.start();
            ProducerTemplate template = context.createProducerTemplate();
            for (String tx : new String[] {"D100:1000", "W200:500", "X999:1"}) {
                System.out.println(tx + " -> " + template.requestBody("direct:tx", (Object) tx));
            }
        }
    }
}
