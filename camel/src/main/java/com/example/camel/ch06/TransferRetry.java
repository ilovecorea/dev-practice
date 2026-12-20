package com.example.camel.ch06;

import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;

import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;

/** 응답을 받지 못한 이체를 재시도하면 이체가 여러 번 처리된다. */
public class TransferRetry {

    /** 이체는 처리했지만 응답이 늦어 호출한 쪽에서는 타임아웃이 발생하는 가짜 은행 */
    static class Bank {
        int deposited;

        void transfer(int amount) throws IOException {
            deposited += amount;
            throw new SocketTimeoutException("Read timed out");
        }
    }

    static class TransferRoutes extends RouteBuilder {
        private final Bank bank;

        TransferRoutes(Bank bank) {
            this.bank = bank;
        }

        @Override
        public void configure() {
            // 잘못된 설정: 입출력 오류를 모두 재시도한다.
            from("direct:bad").routeId("bad")
                .onException(IOException.class)
                    .maximumRedeliveries(2).redeliveryDelay(100)
                    .handled(true).setBody(constant("이체 실패")).end()
                .process(e -> bank.transfer(e.getIn().getBody(Integer.class)));

            // 고친 설정: 연결 실패만 재시도하고, 타임아웃은 결과 미확정으로 남긴다.
            from("direct:good").routeId("good")
                .onException(ConnectException.class)
                    .maximumRedeliveries(2).redeliveryDelay(100)
                    .handled(true).setBody(constant("이체 실패")).end()
                .onException(SocketTimeoutException.class)
                    .maximumRedeliveries(0)
                    .handled(true).setBody(constant("결과 미확정: 은행에 확인 필요")).end()
                .process(e -> bank.transfer(e.getIn().getBody(Integer.class)));
        }
    }

    public static void main(String[] args) throws Exception {
        for (String endpoint : new String[] {"direct:bad", "direct:good"}) {
            Bank bank = new Bank();
            CamelContext context = new DefaultCamelContext();
            context.addRoutes(new TransferRoutes(bank));
            context.start();
            ProducerTemplate template = context.createProducerTemplate();
            Object reply = template.requestBody(endpoint, 10_000);
            System.out.printf("[%s] 응답=%s, 은행에 입금된 금액=%d%n", endpoint, reply, bank.deposited);
            context.stop();
        }
    }
}
