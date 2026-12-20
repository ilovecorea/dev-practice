package com.example.camel.ch02;

import java.nio.charset.Charset;
import java.util.Arrays;
import org.apache.camel.CamelContext;
import org.apache.camel.Exchange;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.dataformat.bindy.fixed.BindyFixedLengthDataFormat;
import org.apache.camel.impl.DefaultCamelContext;

// 한글이 든 전문은 바이트 길이와 글자 수가 다르다. 실패를 재현하고 고친다.
public class BindyKoreanDemo {

    public static void main(String[] args) throws Exception {
        // 예금주 14바이트 = 한글 6바이트 + 공백 8바이트
        byte[] record = ("D100" + "1100012345" + "홍길동        " + "000000150000")
                .getBytes(Charset.forName("MS949"));
        System.out.println("바이트 길이 = " + record.length
                + ", 글자 수 = " + new String(record, "MS949").length());

        try (CamelContext context = new DefaultCamelContext()) {
            context.addRoutes(new RouteBuilder() {
                @Override
                public void configure() {
                    errorHandler(noErrorHandler());      // 오류 로그는 "변환 오류의 원인" 절에서 본다
                    from("direct:bad")
                        .setProperty(Exchange.CHARSET_NAME, constant("MS949"))
                        .unmarshal(new BindyFixedLengthDataFormat(Transfer.class));

                    // 1바이트를 1글자로 읽어 길이를 맞춘다. 한글은 KoreanFormat이 바꾼다.
                    from("direct:good")
                        .setProperty(Exchange.CHARSET_NAME, constant("ISO-8859-1"))
                        .unmarshal(new BindyFixedLengthDataFormat(KoreanTransfer.class))
                        .log("객체: ${body}")
                        .marshal(new BindyFixedLengthDataFormat(KoreanTransfer.class))
                        .convertBodyTo(byte[].class)
                        .removeProperty(Exchange.CHARSET_NAME);
                }
            });
            context.start();
            ProducerTemplate template = context.createProducerTemplate();

            Exchange bad = template.request("direct:bad", e -> e.getMessage().setBody(record));
            System.out.println("direct:bad  -> " + bad.getException());

            byte[] back = template.requestBody("direct:good", record, byte[].class);
            System.out.println("direct:good -> " + back.length + "바이트, 같은 전문인가 = "
                    + Arrays.equals(record, back));
        }
    }
}
