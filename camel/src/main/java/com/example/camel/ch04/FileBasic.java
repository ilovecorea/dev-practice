package com.example.camel.ch04;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.stream.Stream;

import org.apache.camel.CamelContext;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;
import org.apache.camel.support.processor.idempotent.FileIdempotentRepository;

/** 디렉터리의 파일을 읽어 처리하고, 성공한 파일과 실패한 파일을 다른 디렉터리로 옮긴다. */
public class FileBasic {

    static final Path WORK = Paths.get("work/ch04/basic");

    public static void main(String[] args) throws Exception {
        clean(WORK);
        CamelContext context = new DefaultCamelContext();
        // 처리한 파일 이름을 파일에 적어 둔다. 프로그램을 다시 시작해도 남는다.
        context.getRegistry().bind("doneRepo", FileIdempotentRepository
                .fileIdempotentRepository(WORK.resolve("done-names.txt").toFile()));
        context.addRoutes(new FileRoutes(WORK.resolve("in").toString()));
        context.start();

        write("in/a.txt", "100");        // 정상 파일
        write("in/b.txt", "오류");       // 숫자가 아니어서 실패하는 파일
        Thread.sleep(2500);
        write("in/a.txt", "100");        // 같은 이름으로 다시 도착한 파일
        Thread.sleep(2500);

        context.stop();
        try (Stream<Path> files = Files.walk(WORK)) {
            files.filter(Files::isRegularFile).sorted().forEach(System.out::println);
        }
    }

    static class FileRoutes extends RouteBuilder {
        private final String dir;

        FileRoutes(String dir) {
            this.dir = dir;
        }

        @Override
        public void configure() {
            from("file:" + dir + "?charset=UTF-8"
                    + "&move=done/${date:now:yyyyMMdd}/${file:name}"          // 성공하면 옮길 곳
                    + "&moveFailed=failed/${file:name}"                       // 실패하면 옮길 곳
                    + "&idempotent=true&idempotentRepository=#doneRepo"
                    + "&idempotentKey=${file:name}")                          // 같은 이름은 건너뛴다
                .routeId("file-in")
                .convertBodyTo(String.class)
                .process(e -> {
                    long amount = Long.parseLong(e.getIn().getBody(String.class).trim());
                    System.out.println("[처리] " + e.getIn().getHeader("CamelFileName")
                            + " 금액=" + amount);
                });
        }
    }

    static void write(String name, String text) throws Exception {
        Path file = WORK.resolve(name);
        Files.createDirectories(file.getParent());
        Files.write(file, text.getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE);
        System.out.println("[도착] " + name);
    }

    static void clean(Path dir) throws Exception {
        if (Files.exists(dir)) {
            try (Stream<Path> files = Files.walk(dir)) {
                files.sorted((a, b) -> b.compareTo(a)).forEach(p -> p.toFile().delete());
            }
        }
    }
}
