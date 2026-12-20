package com.example.camel.ch03;

import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;

// 같은 메시지를 여러 곳에 보낸다. 보낼 곳이 정해져 있으면 multicast, 실행할 때 정하면 recipientList.
public class MulticastDemo {

    static class Routes extends RouteBuilder {
        @Override
        public void configure() {
            // to를 이어 쓰면 앞 라우트의 결과가 다음 라우트로 들어간다
            from("direct:pipeline").to("direct:ledger").to("direct:notify");

            // multicast는 받은 메시지의 사본을 각각에 보낸다
            from("direct:multicast")
                .multicast().to("direct:ledger", "direct:notify").end();

            // 헤더에 적힌 주소로 보낸다
            from("direct:recipients")
                .choice()
                    .when(simple("${body} > 10000000"))
                        .setHeader("targets", constant("direct:ledger,direct:notify,direct:report"))
                    .otherwise()
                        .setHeader("targets", constant("direct:ledger"))
                .end()
                .recipientList(header("targets"));

            from("direct:ledger").log("원장 <- ${body}").setBody(simple("원장 결과 ${body}"));
            from("direct:notify").log("알림 <- ${body}");
            from("direct:report").log("보고 <- ${body}");
        }
    }

    public static void main(String[] args) throws Exception {
        try (CamelContext context = new DefaultCamelContext()) {
            context.addRoutes(new Routes());
            context.start();
            ProducerTemplate template = context.createProducerTemplate();
            template.sendBody("direct:pipeline", 1000);
            template.sendBody("direct:multicast", 2000);
            template.sendBody("direct:recipients", 3000);
            template.sendBody("direct:recipients", 20000000);
        }
    }
}
