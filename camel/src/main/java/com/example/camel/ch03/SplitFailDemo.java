package com.example.camel.ch03;

import java.util.ArrayList;
import java.util.List;
import org.apache.camel.AggregationStrategy;
import org.apache.camel.CamelContext;
import org.apache.camel.Exchange;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;

// 나눈 메시지 가운데 하나가 실패할 때 처리 범위와 결과가 어떻게 달라지는지 비교한다.
public class SplitFailDemo {

    // 예외를 확인하지 않는 전략
    static class NaiveStrategy implements AggregationStrategy {
        @Override
        public Exchange aggregate(Exchange oldExchange, Exchange newExchange) {
            if (oldExchange == null) {
                return newExchange;
            }
            oldExchange.getMessage().setBody(oldExchange.getMessage().getBody(String.class)
                    + " " + newExchange.getMessage().getBody(String.class));
            return oldExchange;
        }
    }

    // 건별 예외를 결과 목록에 남기는 전략
    static class ResultStrategy implements AggregationStrategy {
        @Override
        @SuppressWarnings("unchecked")
        public Exchange aggregate(Exchange oldExchange, Exchange newExchange) {
            Exception failure = newExchange.getException();
            String line = failure == null
                    ? newExchange.getMessage().getBody(String.class)
                    : newExchange.getMessage().getBody(String.class) + ":실패";
            if (oldExchange == null) {
                List<String> lines = new ArrayList<>();
                lines.add(line);
                newExchange.setException(null);      // 첫 건의 예외가 전체 실패가 되지 않게 지운다
                newExchange.getMessage().setBody(lines);
                return newExchange;
            }
            oldExchange.getMessage().getBody(List.class).add(line);
            return oldExchange;
        }
    }

    static void pay(Exchange e) {
        String amount = e.getMessage().getBody(String.class);
        System.out.print(" [" + amount + " 처리]");
        Long.parseLong(amount);                      // 숫자가 아니면 NumberFormatException
        e.getMessage().setBody(amount + ":성공");
    }

    static class Routes extends RouteBuilder {
        @Override
        public void configure() {
            errorHandler(noErrorHandler());
            from("direct:default")
                .split(body().tokenize(",")).process(SplitFailDemo::pay).end();
            from("direct:stop")
                .split(body().tokenize(",")).stopOnException().process(SplitFailDemo::pay).end();
            from("direct:naive")
                .split(body().tokenize(","), new NaiveStrategy())
                    .process(SplitFailDemo::pay).end();
            from("direct:result")
                .split(body().tokenize(","), new ResultStrategy())
                    .process(SplitFailDemo::pay).end();
        }
    }

    public static void main(String[] args) throws Exception {
        try (CamelContext context = new DefaultCamelContext()) {
            context.addRoutes(new Routes());
            context.start();
            ProducerTemplate template = context.createProducerTemplate();
            for (String uri : new String[] {"default", "stop", "naive", "result"}) {
                for (String body : new String[] {"100,A,300", "A,200,300"}) {
                    System.out.print(uri + " (" + body + ")");
                    Exchange r = template.request("direct:" + uri,
                            e -> e.getMessage().setBody(body));
                    System.out.println();
                    System.out.println("    본문=" + r.getMessage().getBody()
                            + ", 예외=" + (r.getException() == null ? "없음"
                                    : r.getException().getClass().getSimpleName()));
                }
            }
        }
    }
}
