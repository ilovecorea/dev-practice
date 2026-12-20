package com.example.camel.ch02;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.charset.Charset;
import org.apache.camel.Exchange;
import org.apache.camel.RoutesBuilder;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.dataformat.bindy.fixed.BindyFixedLengthDataFormat;
import org.apache.camel.test.junit5.CamelTestSupport;
import org.junit.jupiter.api.Test;

class KoreanTransferTest extends CamelTestSupport {

    private static final Charset MS949 = Charset.forName("MS949");

    @Override
    protected RoutesBuilder createRouteBuilder() {
        return new RouteBuilder() {
            @Override
            public void configure() {
                from("direct:read")
                    .setProperty(Exchange.CHARSET_NAME, constant("ISO-8859-1"))
                    .unmarshal(new BindyFixedLengthDataFormat(KoreanTransfer.class));
                from("direct:write")
                    .setProperty(Exchange.CHARSET_NAME, constant("ISO-8859-1"))
                    .marshal(new BindyFixedLengthDataFormat(KoreanTransfer.class))
                    .convertBodyTo(byte[].class);
            }
        };
    }

    @Test
    void 한글_전문을_읽고_같은_바이트로_쓴다() {
        check("홍길동        ", "홍길동");
    }

    @Test
    void 줄바꿈으로_보이는_바이트가_든_글자도_읽는다() {
        // 0x85는 ISO-8859-1에서 줄바꿈(NEL)이다. MS949 확장 한글에는 0x85가 들어 있다.
        String extended = new String(new byte[] {(byte) 0x85, 0x41}, MS949);
        check(extended + "            ", extended);
    }

    private void check(String field, String name) {
        byte[] record = ("D1001100012345" + field + "000000150000").getBytes(MS949);
        assertEquals(40, record.length);
        KoreanTransfer transfer =
                template.requestBody("direct:read", record, KoreanTransfer.class);
        assertEquals(name, transfer.getName());
        assertArrayEquals(record, template.requestBody("direct:write", transfer, byte[].class));
    }
}
