package com.example.camel.ch01;

import org.apache.camel.CamelContext;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.timer.TimerEndpoint;
import org.apache.camel.impl.DefaultCamelContext;

// 라우트를 시작할 때 자주 만나는 오류 세 가지와, 오류 없이 0이 되는 시간 값을 재현한다.
public class StartErrorDemo {

    static void tryStart(String from, String to) {
        System.out.println("== " + from + " -> " + to);
        try (CamelContext context = new DefaultCamelContext()) {
            context.addRoutes(new RouteBuilder() {
                @Override
                public void configure() {
                    from(from).routeId("bad").to(to);
                }
            });
            context.start();
        } catch (Exception e) {
            Throwable t = e;                             // 맨 안쪽 원인만 출력한다
            while (t.getCause() != null) {
                t = t.getCause();
            }
            System.out.println(t.getClass().getSimpleName() + ": " + t.getMessage());
        }
    }

    public static void main(String[] args) throws Exception {
        tryStart("timer:tick", "ftp:localhost/in");      // camel-ftp 의존성이 없다
        tryStart("timer:tick?perid=1000", "log:a");      // 옵션 이름 오타
        tryStart("timer:tick", "log:a?showAll=yep");     // true/false가 아닌 값

        // 시간 값은 잘못 적어도 오류가 나지 않고 0이 된다.
        try (CamelContext context = new DefaultCamelContext()) {
            for (String period : new String[] {"1000", "5s", "abc"}) {
                TimerEndpoint timer = context.getEndpoint(
                        "timer:t?period=" + period, TimerEndpoint.class);
                System.out.println("period=" + period + " -> " + timer.getPeriod() + "ms");
            }
        }
    }
}
