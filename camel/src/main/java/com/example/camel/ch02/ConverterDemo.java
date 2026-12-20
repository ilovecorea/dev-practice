package com.example.camel.ch02;

import java.time.LocalDate;
import org.apache.camel.CamelContext;
import org.apache.camel.Exchange;
import org.apache.camel.Header;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;

// 타입 변환기를 등록하기 전과 후에 같은 라우트를 호출한다.
public class ConverterDemo {

    public static class DueDate {
        public String next(@Header("txDate") LocalDate date) {   // 헤더는 문자열로 들어온다
            return "다음 납입일 " + date.plusMonths(1);
        }
    }

    static void run(boolean register) throws Exception {
        try (CamelContext context = new DefaultCamelContext()) {
            if (register) {
                context.getTypeConverterRegistry().addTypeConverters(new DateConverter());
            }
            context.addRoutes(new RouteBuilder() {
                @Override
                public void configure() {
                    errorHandler(noErrorHandler());
                    from("direct:convert").convertBodyTo(LocalDate.class);
                    from("direct:due").bean(new DueDate(), "next");
                }
            });
            context.start();
            ProducerTemplate template = context.createProducerTemplate();

            Exchange body = template.request("direct:convert",
                    e -> e.getMessage().setBody("20261220"));
            Exchange header = template.request("direct:due",
                    e -> e.getMessage().setHeader("txDate", "20261220"));
            for (Exchange e : new Exchange[] {body, header}) {
                System.out.println(e.getException() != null
                        ? rootCause(e.getException())
                        : e.getMessage().getBody());
            }
        }
    }

    static Throwable rootCause(Throwable t) {
        return t.getCause() == null ? t : rootCause(t.getCause());
    }

    public static void main(String[] args) throws Exception {
        System.out.println("== 등록하지 않음");
        run(false);
        System.out.println("== DateConverter 등록");
        run(true);
    }
}
