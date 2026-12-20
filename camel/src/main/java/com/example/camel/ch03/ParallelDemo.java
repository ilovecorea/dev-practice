package com.example.camel.ch03;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import org.apache.camel.AggregationStrategy;
import org.apache.camel.CamelContext;
import org.apache.camel.Exchange;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;

// 나눈 메시지를 동시에 처리할 때 끝나는 순서와 모은 결과의 순서를 비교한다.
public class ParallelDemo {

    static final Set<String> finished = Collections.synchronizedSet(new LinkedHashSet<>());

    static Exchange join(Exchange oldExchange, Exchange newExchange) {
        if (oldExchange == null) {
            return newExchange;
        }
        oldExchange.getMessage().setBody(oldExchange.getMessage().getBody(String.class)
                + " " + newExchange.getMessage().getBody(String.class));
        return oldExchange;
    }

    // 본문에 적힌 밀리초만큼 걸리는 작업
    static void work(Exchange e) throws Exception {
        String ms = e.getMessage().getBody(String.class);
        Thread.sleep(Long.parseLong(ms));
        finished.add(ms);
    }

    public static void main(String[] args) throws Exception {
        AggregationStrategy strategy = ParallelDemo::join;
        try (CamelContext context = new DefaultCamelContext()) {
            context.addRoutes(new RouteBuilder() {
                @Override
                public void configure() {
                    from("direct:sequential")
                        .split(body().tokenize(","), strategy)
                            .process(ParallelDemo::work).end();
                    from("direct:parallel")
                        .split(body().tokenize(","), strategy).parallelProcessing()
                            .process(ParallelDemo::work).end();
                    from("direct:parallel-streaming")
                        .split(body().tokenize(","), strategy).parallelProcessing().streaming()
                            .process(ParallelDemo::work).end();
                }
            });
            context.start();
            ProducerTemplate template = context.createProducerTemplate();
            for (String uri : new String[] {"sequential", "parallel", "parallel-streaming"}) {
                finished.clear();
                long start = System.currentTimeMillis();
                Object result = template.requestBody("direct:" + uri, (Object) "600,400,200");
                System.out.printf("%-18s 끝난 순서=%s 모은 결과=[%s] %dms%n", uri, finished, result,
                        System.currentTimeMillis() - start);
            }
        }
    }
}
