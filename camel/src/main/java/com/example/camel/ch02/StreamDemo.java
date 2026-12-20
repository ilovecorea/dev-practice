package com.example.camel.ch02;

import java.io.ByteArrayInputStream;
import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;

// 본문이 InputStream이면 로그 한 줄이 본문을 비운다. streamCaching으로 고친다.
public class StreamDemo {

    static void run(boolean caching) throws Exception {
        try (CamelContext context = new DefaultCamelContext()) {
            context.setStreamCaching(caching);             // 3.14의 기본값은 false
            context.addRoutes(new RouteBuilder() {
                @Override
                public void configure() {
                    from("direct:in").routeId("stream")
                        .log("로그에 찍힌 본문 = [${body}]")     // 여기서 스트림을 끝까지 읽는다
                        .process(e -> System.out.println("streamCaching=" + caching
                                + " 본문 타입 = " + e.getMessage().getBody().getClass()
                                        .getSimpleName()
                                + ", 다음 단계가 읽은 본문 = ["
                                + e.getMessage().getBody(String.class) + "]"));
                }
            });
            context.start();
            ProducerTemplate template = context.createProducerTemplate();
            template.sendBody("direct:in",
                    new ByteArrayInputStream("D100 150000".getBytes("UTF-8")));
        }
    }

    public static void main(String[] args) throws Exception {
        run(false);
        run(true);
    }
}
