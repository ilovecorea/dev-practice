package com.example.camel.ch06;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;

/** 끝내 실패한 메시지의 원본과 실패 원인을 파일로 보관한다. */
public class DeadLetter {

    static class DeadRoutes extends RouteBuilder {
        private final String dir;

        DeadRoutes(String dir) {
            this.dir = dir;
        }

        @Override
        public void configure() {
            errorHandler(deadLetterChannel("direct:dead")
                .maximumRedeliveries(2).redeliveryDelay(100)
                .useOriginalMessage());              // 변환하기 전의 처음 본문을 보관한다.

            from("direct:order").routeId("order")
                .setBody(simple("변환됨(${body})"))
                .process(e -> {
                    throw new IOException("전송 실패");
                });

            from("direct:dead").routeId("dead")
                .errorHandler(noErrorHandler())      // 보관하다 실패해도 다시 direct:dead로 오지 않게 한다.
                .to("file:" + dir + "?fileName=${header.tranNo}.msg&charset=UTF-8")
                .setBody(simple("라우트=${exchangeProperty.CamelFailureRouteId}\n"
                        + "원인=${exception.class.name}: ${exception.message}\n"))
                .to("file:" + dir + "?fileName=${header.tranNo}.cause&charset=UTF-8")
                .setBody(simple("${header.tranNo} 보관됨"));
        }
    }

    public static void main(String[] args) throws Exception {
        Path dir = Paths.get("work/ch06/dead");
        CamelContext context = new DefaultCamelContext();
        context.addRoutes(new DeadRoutes(dir.toString()));
        context.start();
        ProducerTemplate template = context.createProducerTemplate();
        Object reply = template.requestBodyAndHeader("direct:order", "이체 10000원", "tranNo", "0001");
        System.out.println("[호출한 쪽] 예외 없이 받은 본문=" + reply);
        context.stop();

        try (Stream<Path> files = Files.list(dir)) {
            for (Path file : (Iterable<Path>) files.sorted()::iterator) {
                System.out.println("[" + file.getFileName() + "]");
                Files.readAllLines(file).forEach(System.out::println);
            }
        }
    }
}
