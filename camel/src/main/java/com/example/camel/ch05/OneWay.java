package com.example.camel.ch05;

import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;

/** sync=false면 보내기만 하고 응답을 기다리지 않는다. */
public class OneWay {

    public static void main(String[] args) throws Exception {
        CamelContext context = new DefaultCamelContext();
        Codecs.bind(context);
        context.addRoutes(new RouteBuilder() {
            @Override
            public void configure() {
                from("netty:tcp://127.0.0.1:9152?sync=false&" + Codecs.OPTIONS).routeId("notice-in")
                    .delay(1000).syncDelayed()
                    .process(e -> {
                        System.out.println("[서버] 처리 " + e.getIn().getBody(String.class));
                        e.getMessage().setBody("아무도 받지 않는 응답");
                    });
                from("direct:notice").routeId("notice-out")
                    .to("netty:tcp://127.0.0.1:9152?sync=false&" + Codecs.OPTIONS);
            }
        });
        context.start();

        ProducerTemplate template = context.createProducerTemplate();
        TcpClient.call(template, "direct:notice", "0001|NOTICE|입금 알림");
        Thread.sleep(1500);
        context.stop();
    }
}
