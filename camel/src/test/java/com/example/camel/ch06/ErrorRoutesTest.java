package com.example.camel.ch06;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ErrorRoutesTest {

    interface Work {
        void run(ProducerTemplate template) throws Exception;
    }

    @Test
    void 타임아웃은_재시도하지_않는다() throws Exception {
        TransferRetry.Bank bank = new TransferRetry.Bank();
        with(new TransferRetry.TransferRoutes(bank), template -> {
            assertEquals("결과 미확정: 은행에 확인 필요", template.requestBody("direct:good", 100));
            assertEquals(100, bank.deposited);
            template.requestBody("direct:bad", 100);
            assertEquals(400, bank.deposited);          // 처음 100 + 세 번 처리된 300
        });
    }

    @Test
    void 실패한_원본과_원인을_보관한다(@TempDir Path dir) throws Exception {
        with(new DeadLetter.DeadRoutes(dir.toString()), template -> {
            template.sendBodyAndHeader("direct:order", "원본", "tranNo", "7");
            assertEquals("원본", new String(Files.readAllBytes(dir.resolve("7.msg")), "UTF-8"));
            String cause = new String(Files.readAllBytes(dir.resolve("7.cause")), "UTF-8");
            assertTrue(cause.contains("java.io.IOException: 전송 실패"));
        });
    }

    @Test
    void handled와_continued는_다음_단계에서_달라진다() throws Exception {
        with(new HandledContinued.CompareRoutes(), template -> {
            assertEquals("대체 응답", template.requestBody("direct:handled", "요청"));
            assertEquals("대체 응답 + 다음 단계", template.requestBody("direct:continued", "요청"));
        });
    }

    private static void with(RouteBuilder routes, Work work) throws Exception {
        try (CamelContext context = new DefaultCamelContext()) {
            context.addRoutes(routes);
            context.start();
            work.run(context.createProducerTemplate());
        }
    }
}
