package com.example.camel.ch02;

import java.util.Map;
import org.apache.camel.Body;
import org.apache.camel.CamelContext;
import org.apache.camel.Exchange;
import org.apache.camel.Header;
import org.apache.camel.Processor;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;

// 수수료 계산을 Processor와 Bean으로 각각 작성하고, getOut()의 함정을 재현한다.
public class ProcessorBeanDemo {

    // Exchange를 직접 다룬다. Camel 없이는 호출할 수 없다.
    static class FeeProcessor implements Processor {
        @Override
        public void process(Exchange exchange) {
            long amount = exchange.getMessage().getBody(Long.class);
            exchange.getMessage().setBody(amount + 500);
        }
    }

    // Camel을 모르는 보통 클래스. 어노테이션으로 무엇을 받을지만 적는다.
    public static class FeeService {
        public long addFee(@Body long amount, @Header("grade") String grade) {
            return "VIP".equals(grade) ? amount : amount + 500;
        }
    }

    public static void main(String[] args) throws Exception {
        try (CamelContext context = new DefaultCamelContext()) {
            context.addRoutes(new RouteBuilder() {
                @Override
                public void configure() {
                    from("direct:processor").process(new FeeProcessor());
                    from("direct:bean").bean(new FeeService(), "addFee");

                    // getOut()은 빈 메시지를 새로 만들어 기존 헤더가 사라진다.
                    from("direct:getOut").process(e -> e.getOut().setBody("새 본문"));
                    from("direct:getMessage").process(e -> e.getMessage().setBody("새 본문"));
                }
            });
            context.start();
            ProducerTemplate template = context.createProducerTemplate();
            for (String uri : new String[] {"direct:processor", "direct:bean"}) {
                Object vip = template.requestBodyAndHeader(uri, "10000", "grade", "VIP");
                System.out.println(uri + " = " + vip + " " + vip.getClass().getSimpleName());
            }
            for (String uri : new String[] {"direct:getOut", "direct:getMessage"}) {
                Exchange result = template.request(uri, e -> {
                    e.getMessage().setBody("본문");
                    e.getMessage().setHeader("txId", "T-001");
                });
                Map<String, Object> headers = result.getMessage().getHeaders();
                System.out.println(uri + " 헤더 = " + headers);
            }
        }
    }
}
