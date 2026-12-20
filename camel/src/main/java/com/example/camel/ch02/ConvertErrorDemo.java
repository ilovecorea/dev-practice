package com.example.camel.ch02;

import org.apache.camel.CamelContext;
import org.apache.camel.Exchange;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.dataformat.bindy.fixed.BindyFixedLengthDataFormat;
import org.apache.camel.impl.DefaultCamelContext;
import org.apache.camel.model.dataformat.JsonLibrary;

// 잘못된 전문과 JSON을 보내 변환 오류의 원인을 출력한다.
public class ConvertErrorDemo {

    public static void main(String[] args) throws Exception {
        try (CamelContext context = new DefaultCamelContext()) {
            context.addRoutes(new RouteBuilder() {
                @Override
                public void configure() {
                    errorHandler(noErrorHandler());      // 출력이 길어지지 않게 오류 로그를 끈다
                    from("direct:fixed")
                        .unmarshal(new BindyFixedLengthDataFormat(Transfer.class));
                    from("direct:json")
                        .unmarshal().json(JsonLibrary.Jackson, Transfer.class);

                    // 기본 오류 처리기를 쓰는 라우트. 단계에 id를 붙이면 로그에서 찾기 쉽다
                    from("direct:logged").errorHandler(defaultErrorHandler())
                        .routeId("transfer-in")
                        .unmarshal(new BindyFixedLengthDataFormat(Transfer.class))
                            .id("parse-transfer");
                }
            });
            context.start();
            ProducerTemplate t = context.createProducerTemplate();
            String head = "D100" + "1100012345" + "HONG GILDONG  ";
            send(t, "direct:fixed", head + "00000015O000");       // 숫자 0 대신 영문자 O
            send(t, "direct:fixed", head + "150000");             // 6글자 모자란다
            send(t, "direct:json", "{\"txCode\":\"D100\",\"amt\":150000}");
            send(t, "direct:json", "{\"txCode\":\"D100\",\"amount\":\"15만원\"}");
            send(t, "direct:logged", head + "150000");
        }
    }

    static void send(ProducerTemplate template, String uri, String body) {
        Exchange result = template.request(uri, e -> e.getMessage().setBody(body));
        System.out.println("== " + uri + " [" + body + "]");
        for (Throwable c = result.getException(); c != null; c = c.getCause()) {
            System.out.println(c.getClass().getSimpleName() + ": " + c.getMessage());
        }
    }
}
