package com.example.camel.ch03;

import org.apache.camel.AggregationStrategy;
import org.apache.camel.CamelContext;
import org.apache.camel.Exchange;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;

// 따로 들어온 메시지를 지점별로 모은다. 3건이 차거나 1초 동안 새 메시지가 없으면 내보낸다.
public class AggregateDemo {

    // 첫 메시지는 oldExchange가 null이다. 두 번째부터 앞에서 돌려준 값이 들어온다.
    static class JoinStrategy implements AggregationStrategy {
        @Override
        public Exchange aggregate(Exchange oldExchange, Exchange newExchange) {
            if (oldExchange == null) {
                return newExchange;
            }
            String joined = oldExchange.getMessage().getBody(String.class)
                    + "," + newExchange.getMessage().getBody(String.class);
            oldExchange.getMessage().setBody(joined);
            return oldExchange;
        }
    }

    static class Routes extends RouteBuilder {
        @Override
        public void configure() {
            from("direct:tx").routeId("collect")
                .aggregate(header("branch"), new JoinStrategy())    // 묶는 기준
                    .completionSize(3)                              // 완료 조건 1
                    .completionTimeout(1000)                        // 완료 조건 2
                    .forceCompletionOnStop()                        // 종료할 때 남은 묶음 처리
                .log("${exchangeProperty.CamelAggregatedCorrelationKey}"
                        + " ${exchangeProperty.CamelAggregatedSize}건"
                        + " [${body}] 완료 조건=${exchangeProperty.CamelAggregatedCompletedBy}")
                .to("mock:result");
        }
    }

    public static void main(String[] args) throws Exception {
        try (CamelContext context = new DefaultCamelContext()) {
            context.addRoutes(new Routes());
            context.start();
            ProducerTemplate template = context.createProducerTemplate();
            String[][] txs = {{"서울", "100"}, {"부산", "10"}, {"서울", "200"},
                              {"부산", "20"}, {"서울", "300"}};
            for (String[] tx : txs) {
                template.sendBodyAndHeader("direct:tx", tx[1], "branch", tx[0]);
            }
            Thread.sleep(2500);                                     // 부산은 시간 초과로 완료된다
            template.sendBodyAndHeader("direct:tx", "1", "branch", "대구");
        }                                                           // 대구는 종료할 때 완료된다
    }
}
