package com.example.camel.ch08;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.net.ConnectException;

import org.apache.camel.CamelExecutionException;
import org.apache.camel.RoutesBuilder;
import org.apache.camel.builder.AdviceWith;
import org.apache.camel.component.mock.MockEndpoint;
import org.apache.camel.test.junit5.CamelTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// 원장 시스템과 Kafka 브로커 없이 TransferRoute 를 그대로 테스트한다.
class TransferRouteTest extends CamelTestSupport {

    private MockEndpoint ledger;
    private MockEndpoint result;
    private MockEndpoint failed;

    @Override
    protected RoutesBuilder createRouteBuilder() {
        return new TransferRoute();                   // 운영에서 쓰는 라우트 클래스를 그대로 쓴다
    }

    @Override
    public boolean isUseAdviceWith() {
        return true;                                  // 라우트를 바꾼 뒤 직접 start() 하겠다는 뜻이다
    }

    @BeforeEach
    void replaceExternalEndpoints() throws Exception {
        AdviceWith.adviceWith(context, "transfer", route -> {
            route.weaveById("call-ledger").replace().to("mock:ledger");
            route.weaveById("send-result").replace().to("mock:result");
            route.weaveById("save-failed").replace().to("mock:failed");
        });
        context.start();
        ledger = getMockEndpoint("mock:ledger");
        result = getMockEndpoint("mock:result");
        failed = getMockEndpoint("mock:failed");
    }

    @Test
    void 원장_응답을_결과_토픽으로_보낸다() throws Exception {
        ledger.whenAnyExchangeReceived(e -> e.getMessage().setBody("승인"));
        ledger.expectedHeaderReceived("amount", 1000);
        result.expectedBodiesReceived("승인");
        failed.expectedMessageCount(0);

        template.sendBodyAndHeader("direct:transfer", "110-001>220-002", "amount", 1000);

        MockEndpoint.assertIsSatisfied(context);      // 모든 mock 의 기대를 한 번에 확인한다
    }

    @Test
    void 통신_오류는_세_번_시도하고_보관한다() throws Exception {
        ledger.whenAnyExchangeReceived(e -> {
            throw new ConnectException("Connection refused");
        });
        ledger.expectedMessageCount(3);               // 처음 1번 + 재시도 2번
        result.expectedMessageCount(0);
        failed.expectedBodiesReceived("110-001>220-002");

        template.sendBodyAndHeader("direct:transfer", "110-001>220-002", "amount", 1000);

        MockEndpoint.assertIsSatisfied(context);
    }

    @Test
    void 금액이_0이면_원장을_호출하지_않는다() throws Exception {
        ledger.expectedMessageCount(0);
        failed.expectedMessageCount(0);

        assertThrows(CamelExecutionException.class,
                () -> template.sendBodyAndHeader("direct:transfer", "이체", "amount", 0));

        MockEndpoint.assertIsSatisfied(context);
    }
}
