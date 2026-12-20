package com.example.camel.ch01;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.main.Main;

// PlainFileCopy 와 같은 일을 하는 라우트
public class CamelFileCopy extends RouteBuilder {

    @Override
    public void configure() {
        from("file:work/ch01/in?include=.*[.]txt&delay=500&move=.done&charset=UTF-8")
            .routeId("file-copy")
            .setBody(simple("${bodyAs(String).toUpperCase()}"))
            .to("file:work/ch01/out?tempFileName=${file:name}.tmp&charset=UTF-8")
            .log("처리 ${file:name} -> ${body}");
    }

    public static void main(String[] args) throws Exception {
        Path in = Files.createDirectories(Paths.get("work/ch01/in"));
        Files.write(in.resolve("b.txt"), "deposit 2000".getBytes(StandardCharsets.UTF_8));

        Main main = new Main();
        main.configure().addRoutesBuilder(new CamelFileCopy());
        main.configure().setDurationMaxMessages(1);      // 1건을 처리하면 종료
        main.run(args);
    }
}
