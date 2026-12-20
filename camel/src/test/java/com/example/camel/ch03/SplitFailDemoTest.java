package com.example.camel.ch03;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.apache.camel.Exchange;
import org.apache.camel.RoutesBuilder;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.test.junit5.CamelTestSupport;
import org.junit.jupiter.api.Test;

class SplitFailDemoTest extends CamelTestSupport {

    @Override
    protected RoutesBuilder createRouteBuilder() {
        return new RouteBuilder() {
            @Override
            public void configure() {
                // 기본 오류 처리기를 쓸 때도 결과가 같은지 확인한다
                from("direct:default")
                    .split(body().tokenize(","), new SplitFailDemo.ResultStrategy())
                        .process(SplitFailDemo::pay).end()
                    .setHeader("done", constant(true));
                from("direct:naive")
                    .split(body().tokenize(","), new SplitFailDemo.NaiveStrategy())
                        .process(SplitFailDemo::pay).end();
            }
        };
    }

    @Test
    void 결과_전략은_실패한_건을_목록에_남긴다() {
        for (String body : new String[] {"A,200", "200,A"}) {
            Exchange r = template.request("direct:default", e -> e.getMessage().setBody(body));
            assertNull(r.getException());
            assertEquals(true, r.getMessage().getHeader("done"));
            assertEquals("A,200".equals(body) ? "[A:실패, 200:성공]" : "[200:성공, A:실패]",
                    r.getMessage().getBody().toString());
        }
    }

    @Test
    void 예외를_확인하지_않는_전략은_첫_건만_실패로_알린다() {
        assertNotNull(template.request("direct:naive",
                e -> e.getMessage().setBody("A,200")).getException());
        assertNull(template.request("direct:naive",
                e -> e.getMessage().setBody("200,A")).getException());
    }
}
