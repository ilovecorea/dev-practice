package com.example.camel.ch05;

import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;

/** 연결 하나로 요청 두 건을 겹쳐 보낸다. 인자: default(기본 짝 맞추기) | tran-no(거래번호로 짝 맞추기) */
public class Interleave {

    public static void main(String[] args) throws Exception {
        boolean byTranNo = args.length > 0 && args[0].equals("tran-no");
        CamelContext context = new DefaultCamelContext();
        Codecs.bind(context);
        TranNoCorrelation correlation = new TranNoCorrelation();
        correlation.setTimeout(5000);            // 이 시간이 지나도 응답이 없으면 실패로 끝낸다.
        context.getRegistry().bind("tranNo", correlation);

        // producerPoolEnabled=false면 요청이 모두 연결 하나를 함께 쓴다.
        String option = "&producerPoolEnabled=false"
                + (byTranNo ? "&correlationManager=#tranNo" : "&requestTimeout=5000");
        context.addRoutes(new RouteBuilder() {
            @Override
            public void configure() {
                from("direct:bank").to("netty:tcp://127.0.0.1:9150?" + Codecs.OPTIONS + option);
            }
        });
        context.start();

        ProducerTemplate template = context.createProducerTemplate();
        Thread first = new Thread(() -> TcpClient.call(template, "direct:bank", "0001|SLOW|이체"));
        Thread second = new Thread(() -> TcpClient.call(template, "direct:bank", "0002|SLOW|이체"));
        first.start();
        Thread.sleep(500);
        second.start();                          // 0001의 응답이 오기 전에 보낸다.
        first.join(10_000);
        second.join(10_000);
        System.out.println("[확인] 0001이 아직 기다리는가? " + first.isAlive());
        System.exit(0);                          // 기다리는 스레드가 남아 있어도 끝낸다.
    }
}
