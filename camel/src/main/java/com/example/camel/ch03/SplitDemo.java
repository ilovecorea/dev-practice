package com.example.camel.ch03;

import java.io.BufferedWriter;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.camel.CamelContext;
import org.apache.camel.Exchange;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;

// 큰 파일을 줄 단위로 나눈다. 인자가 stream이면 한 줄씩 읽고, 없으면 모두 나눈 뒤 처리한다.
public class SplitDemo {

    public static void main(String[] args) throws Exception {
        boolean streaming = args.length > 0 && args[0].equals("stream");
        File file = createFile(300_000);
        AtomicInteger count = new AtomicInteger();

        try (CamelContext context = new DefaultCamelContext()) {
            context.addRoutes(new RouteBuilder() {
                @Override
                public void configure() {
                    errorHandler(noErrorHandler());
                    from("direct:in")
                        .split(body().tokenize("\n")).streaming(streaming)
                            .process(e -> {
                                // 첫 줄과 마지막 줄에서만 속성을 출력한다
                                boolean last = e.getProperty(
                                        Exchange.SPLIT_COMPLETE, Boolean.class);
                                if (count.incrementAndGet() == 1 || last) {
                                    System.out.println("순번=" + e.getProperty(Exchange.SPLIT_INDEX)
                                            + " 전체=" + e.getProperty(Exchange.SPLIT_SIZE)
                                            + " 마지막=" + last);
                                }
                            })
                        .end();
                }
            });
            context.start();
            ProducerTemplate template = context.createProducerTemplate();
            long start = System.currentTimeMillis();
            Exchange result = template.request("direct:in", e -> e.getMessage().setBody(file));
            long elapsed = System.currentTimeMillis() - start;
            System.out.println("streaming=" + streaming + " 처리 " + count + "건, "
                    + elapsed + "ms, 오류=" + cause(result.getException()));
        }
    }

    static Throwable cause(Throwable t) {           // 맨 안쪽 원인을 찾는다
        return t == null || t.getCause() == null ? t : cause(t.getCause());
    }

    static File createFile(int lines) throws Exception {
        Path path = Files.createDirectories(Paths.get("work/ch03")).resolve("big.txt");
        try (BufferedWriter w = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            for (int i = 1; i <= lines; i++) {
                w.write(String.format("D100,%010d,%0100d%n", i, i));
            }
        }
        return path.toFile();
    }
}
