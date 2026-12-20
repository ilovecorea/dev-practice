package com.example.camel.ch07;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.apache.camel.CamelExecutionException;
import org.apache.camel.RoutesBuilder;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.mock.MockEndpoint;
import org.apache.camel.spi.IdempotentRepository;
import org.apache.camel.support.processor.idempotent.MemoryIdempotentRepository;
import org.apache.camel.test.junit5.CamelTestSupport;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

// 브로커 없이 멱등 소비자의 동작만 확인한다. kafka: 대신 direct: 로 메시지를 넣는다.
class IdempotentFailureTest extends CamelTestSupport {

    private final IdempotentRepository repository =
            MemoryIdempotentRepository.memoryIdempotentRepository(100);

    @Override
    protected RoutesBuilder createRouteBuilder() {
        return new RouteBuilder() {
            @Override
            public void configure() {
                from("direct:pay")
                    .idempotentConsumer(header("txId"), repository)
                        .to("mock:ledger");
            }
        };
    }

    @Test
    void 같은_거래_번호는_한_번만_처리한다() throws Exception {
        MockEndpoint ledger = getMockEndpoint("mock:ledger");
        ledger.expectedMessageCount(1);

        template.sendBodyAndHeader("direct:pay", "출금", "txId", "TX-01");
        template.sendBodyAndHeader("direct:pay", "출금", "txId", "TX-01");

        ledger.assertIsSatisfied();
        assertTrue(repository.contains("TX-01"));
    }

    @Test
    void 처리에_실패하면_번호를_지워_다시_받을_수_있다() throws Exception {
        MockEndpoint ledger = getMockEndpoint("mock:ledger");
        ledger.whenExchangeReceived(1, e -> {          // 첫 번째 메시지만 실패시킨다
            throw new IllegalStateException("DB 연결 실패");
        });
        ledger.expectedMessageCount(2);

        Assertions.assertThrows(CamelExecutionException.class,
                () -> template.sendBodyAndHeader("direct:pay", "출금", "txId", "TX-02"));
        assertFalse(repository.contains("TX-02"));     // 실패하면 저장소에서 지운다

        template.sendBodyAndHeader("direct:pay", "출금", "txId", "TX-02");
        ledger.assertIsSatisfied();
        assertTrue(repository.contains("TX-02"));
    }
}
