package com.example.camel.ch02;

import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.dataformat.bindy.fixed.BindyFixedLengthDataFormat;
import org.apache.camel.impl.DefaultCamelContext;
import org.apache.camel.model.dataformat.JsonLibrary;

// 고정 길이 전문 -> 객체 -> JSON, 그리고 반대 방향
public class BindyDemo {

    public static void main(String[] args) throws Exception {
        try (CamelContext context = new DefaultCamelContext()) {
            context.addRoutes(new RouteBuilder() {
                @Override
                public void configure() {
                    BindyFixedLengthDataFormat fixed =
                            new BindyFixedLengthDataFormat(Transfer.class);

                    from("direct:toJson")
                        .unmarshal(fixed)                              // 전문 -> Transfer
                        .log("객체: ${body}")
                        .marshal().json(JsonLibrary.Jackson)           // Transfer -> JSON
                        .convertBodyTo(String.class);

                    from("direct:toFixed")
                        .unmarshal().json(JsonLibrary.Jackson, Transfer.class)
                        .marshal(fixed)                                // Transfer -> 전문
                        .convertBodyTo(String.class);
                }
            });
            context.start();
            ProducerTemplate template = context.createProducerTemplate();
            String record = "D100" + "1100012345" + "HONG GILDONG  " + "000000150000";
            String json = template.requestBody("direct:toJson", record, String.class);
            System.out.println("JSON: " + json);
            String back = template.requestBody("direct:toFixed", json, String.class);
            System.out.println("전문: [" + back + "]");
            System.out.println("같은 전문인가 = " + record.equals(back));
        }
    }
}
