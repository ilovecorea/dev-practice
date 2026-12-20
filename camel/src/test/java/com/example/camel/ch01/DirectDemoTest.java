package com.example.camel.ch01;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.apache.camel.RoutesBuilder;
import org.apache.camel.test.junit5.CamelTestSupport;
import org.junit.jupiter.api.Test;

// CamelTestSupport가 CamelContext를 만들고 시작한 뒤 template을 넣어 준다.
class DirectDemoTest extends CamelTestSupport {

    @Override
    protected RoutesBuilder createRouteBuilder() {
        return new DirectDemo.Routes();
    }

    @Test
    void 입금과_출금은_공통_라우트를_거쳐_응답한다() {
        assertEquals("입금 1000원 처리 완료",
                template.requestBody("direct:deposit", "1000원", String.class));
        assertEquals("출금 500원 처리 완료",
                template.requestBody("direct:withdraw", "500원", String.class));
    }
}
