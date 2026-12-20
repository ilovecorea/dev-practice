package com.example.camel.ch04;

import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.apache.camel.CamelContext;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;

/** 다른 프로그램이 쓰고 있는 파일을 읽는 상황. 인자: none|changed|done [한 줄을 쓰는 간격(ms)] */
public class PartialFile {

    public static void main(String[] args) throws Exception {
        String mode = args.length > 0 ? args[0] : "none";
        long interval = args.length > 1 ? Long.parseLong(args[1]) : 300;
        Path in = Paths.get("work/ch04/partial-" + mode);
        FileBasic.clean(in);
        Files.createDirectories(in);

        CamelContext context = new DefaultCamelContext();
        context.addRoutes(new RouteBuilder() {
            @Override
            public void configure() {
                from("file:" + in + "?move=.done" + option(mode)).routeId("partial")
                    .convertBodyTo(String.class)
                    .process(e -> System.out.println("[수신] "
                            + e.getIn().getBody(String.class).split("\n").length + "줄"));
            }
        });
        context.start();

        // 10줄짜리 파일을 한 줄씩 쓴다. 간격이 0.3초면 모두 쓰는 데 3초가 걸린다.
        Path file = in.resolve("transfer.txt");
        try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            for (int i = 1; i <= 10; i++) {
                w.write("이체 " + i + "\n");
                w.flush();
                Thread.sleep(interval);
            }
        }
        System.out.println("[송신] 10줄을 모두 썼습니다");
        if (mode.equals("done")) {
            Files.createFile(in.resolve("transfer.txt.done"));   // 다 썼다는 표시
        }
        Thread.sleep(4000);
        context.stop();
    }

    static String option(String mode) {
        switch (mode) {
            case "changed":
                // 1초 간격으로 크기와 수정 시각을 비교해, 바뀌지 않으면 읽는다.
                return "&readLock=changed&readLockCheckInterval=1000&readLockTimeout=5000";
            case "done":
                // transfer.txt.done 파일이 생긴 뒤에 transfer.txt를 읽는다.
                return "&doneFileName=${file:name}.done";
            default:
                return "";
        }
    }
}
