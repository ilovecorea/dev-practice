package com.example.camel.ch07;

import java.io.File;

import org.apache.camel.CamelContext;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.kafka.KafkaConstants;
import org.apache.camel.component.kafka.KafkaManualCommit;
import org.apache.camel.impl.DefaultCamelContext;
import org.apache.camel.spi.IdempotentRepository;
import org.apache.camel.support.processor.idempotent.FileIdempotentRepository;
import org.apache.camel.support.processor.idempotent.MemoryIdempotentRepository;

// 거래 번호로 중복을 걸러 낸다.
// 사용법: PayIdempotent <memory|file|lazy> <강제 종료 위치|none>
public class PayIdempotent {

    public static void main(String[] args) throws Exception {
        String mode = args[0];
        Ledger ledger = new Ledger("idem-" + mode, args[1]);

        // memory: JVM 메모리에만 저장한다. file, lazy: 파일에 거래 번호를 한 줄씩 적는다.
        IdempotentRepository repository = "memory".equals(mode)
                ? MemoryIdempotentRepository.memoryIdempotentRepository(1000)
                : FileIdempotentRepository.fileIdempotentRepository(
                        new File("build/ch07/idem-" + mode + ".keys"));

        CamelContext context = new DefaultCamelContext();
        context.addRoutes(new RouteBuilder() {
            @Override
            public void configure() {
                from("kafka:camel-pay?brokers=localhost:9092&autoOffsetReset=earliest"
                        + "&groupId=idem-" + mode
                        + "&autoCommitEnable=false&allowManualCommit=true")
                    .routeId("pay-idempotent")
                    .idempotentConsumer(header("txId"), repository)
                        .eager(!"lazy".equals(mode))     // true(기본값): 처리하기 전에 번호를 저장한다
                        .skipDuplicate(false)            // 중복도 블록으로 들여보내 로그를 남긴다
                        .choice()
                            .when(exchangeProperty("CamelDuplicateMessage").isEqualTo(true))
                                .process(e -> System.out.println("중복이라 건너뜀 "
                                        + e.getIn().getHeader("txId", String.class)))
                            .otherwise()
                                .process(ledger::pay)
                        .end()
                    .end()
                    .process(e -> e.getIn().getHeader(KafkaConstants.MANUAL_COMMIT,
                            KafkaManualCommit.class).commit());
            }
        });
        context.start();
        Thread.sleep(20_000);
        context.stop();
        ledger.report();
    }
}
