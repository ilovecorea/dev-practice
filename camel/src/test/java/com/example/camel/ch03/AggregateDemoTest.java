package com.example.camel.ch03;

import org.apache.camel.RoutesBuilder;
import org.apache.camel.component.mock.MockEndpoint;
import org.apache.camel.test.junit5.CamelTestSupport;
import org.junit.jupiter.api.Test;

class AggregateDemoTest extends CamelTestSupport {

    @Override
    protected RoutesBuilder createRouteBuilder() {
        return new AggregateDemo.Routes();
    }

    @Test
    void 세_건이_차면_바로_나머지는_시간_초과로_내보낸다() throws Exception {
        MockEndpoint result = getMockEndpoint("mock:result");
        result.expectedBodiesReceived("1,2,3", "4");
        for (int i = 1; i <= 4; i++) {
            template.sendBodyAndHeader("direct:tx", String.valueOf(i), "branch", "서울");
        }
        result.assertIsSatisfied(5000);
    }
}
