package com.example.camel.ch03;

import org.apache.camel.AggregationStrategy;
import org.apache.camel.CamelContext;
import org.apache.camel.Exchange;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;

// 여러 건이 든 요청을 나누어 처리하고, 결과를 응답 하나로 모은다.
public class SplitAggregateDemo {

    static class SumStrategy implements AggregationStrategy {
        @Override
        public Exchange aggregate(Exchange oldExchange, Exchange newExchange) {
            if (oldExchange == null) {
                return newExchange;
            }
            long sum = oldExchange.getMessage().getBody(Long.class)
                    + newExchange.getMessage().getBody(Long.class);
            oldExchange.getMessage().setBody(sum);
            return oldExchange;
        }
    }

    public static void main(String[] args) throws Exception {
        try (CamelContext context = new DefaultCamelContext()) {
            context.addRoutes(new RouteBuilder() {
                @Override
                public void configure() {
                    // 전략이 없으면 split 다음 단계는 나누기 전 본문을 받는다
                    from("direct:noStrategy")
                        .split(body().tokenize(","))
                            .convertBodyTo(Long.class)
                        .end()
                        .setBody(simple("응답: ${body}"));

                    from("direct:sum")
                        .split(body().tokenize(","), new SumStrategy())
                            .convertBodyTo(Long.class)
                            .log("${exchangeProperty.CamelSplitIndex}번 ${body}원")
                        .end()                                  // 여기까지가 나눈 메시지의 처리
                        .setBody(simple("응답: 합계 ${body}원"));
                }
            });
            context.start();
            ProducerTemplate template = context.createProducerTemplate();
            System.out.println(template.requestBody("direct:noStrategy", (Object) "100,200,300"));
            System.out.println(template.requestBody("direct:sum", (Object) "100,200,300"));
        }
    }
}
