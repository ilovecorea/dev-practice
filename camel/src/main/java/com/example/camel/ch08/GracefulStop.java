package com.example.camel.ch08;

import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.main.Main;

// 한 건에 2초 걸리는 일 3건을 받은 직후 종료 신호를 보내 본다.
// 사용법: GracefulStop <종료 제한 시간(초)>
public class GracefulStop {

    public static void main(String[] args) throws Exception {
        Main main = new Main();
        main.configure().withShutdownTimeout(Integer.parseInt(args[0]));
        main.configure().addRoutesBuilder(new RouteBuilder() {
            @Override
            public void configure() {
                from("timer:once?repeatCount=1").routeId("make-jobs")
                    .process(e -> {
                        for (int i = 1; i <= 3; i++) {
                            getCamelContext().createProducerTemplate().sendBody("seda:jobs", i);
                        }
                    });
                from("seda:jobs").routeId("work")
                    .process(e -> {
                        log.info("작업 {} 시작", e.getIn().getBody());
                        Thread.sleep(2000);
                        log.info("작업 {} 끝", e.getIn().getBody());
                    });
            }
        });
        main.run();
    }
}
