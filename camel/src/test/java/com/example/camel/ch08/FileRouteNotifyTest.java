package com.example.camel.ch08;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import org.apache.camel.RoutesBuilder;
import org.apache.camel.builder.NotifyBuilder;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.test.junit5.CamelTestSupport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// 파일을 주기적으로 읽는 라우트는 언제 처리가 끝나는지 알 수 없다. NotifyBuilder 로 끝날 때까지 기다린다.
class FileRouteNotifyTest extends CamelTestSupport {

    @TempDir
    static Path dir;

    @Override
    protected RoutesBuilder createRouteBuilder() {
        return new RouteBuilder() {
            @Override
            public void configure() {
                from("file:" + dir + "/in?initialDelay=0&delay=200").routeId("file-in")
                    .convertBodyTo(String.class, "UTF-8")
                    .setBody(simple("${body} 처리함"))
                    .to("file:" + dir + "/out");
            }
        };
    }

    @Test
    void 파일_두_개를_모두_옮긴다() throws Exception {
        NotifyBuilder notify = new NotifyBuilder(context)
                .fromRoute("file-in").whenCompleted(2)     // 이 라우트에서 2건이 성공하면 참이 된다
                .create();

        template.sendBodyAndHeader("file:" + dir + "/in", "첫째", "CamelFileName", "a.txt");
        template.sendBodyAndHeader("file:" + dir + "/in", "둘째", "CamelFileName", "b.txt");

        assertTrue(notify.matches(5, TimeUnit.SECONDS));   // 최대 5초 기다린다
        assertEquals("첫째 처리함",
                new String(Files.readAllBytes(dir.resolve("out/a.txt")), "UTF-8"));
    }
}
