package com.example.camel.ch07;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.camel.Exchange;

// 업무 처리를 대신하는 장부. 출금할 때마다 파일에 거래 번호를 한 줄 적는다.
public class Ledger {

    private final Path file;
    private final String haltAt;   // "before:TX-06", "after:TX-06", "none"

    public Ledger(String name, String haltAt) throws IOException {
        this.file = Paths.get("build/ch07/" + name + ".ledger");
        this.haltAt = haltAt;
        Files.createDirectories(file.getParent());
    }

    public void pay(Exchange e) throws IOException {
        String txId = e.getIn().getHeader("txId", String.class);
        haltIf("before:" + txId);
        Files.write(file, (txId + "\n").getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        System.out.println("출금 " + txId);
        haltIf("after:" + txId);
    }

    // halt 는 종료 훅을 실행하지 않고 JVM을 바로 끝낸다. kill -9 나 서버 전원이 꺼진 상황과 같다.
    private void haltIf(String point) {
        if (point.equals(haltAt)) {
            System.out.println("강제 종료 " + point);
            System.out.flush();
            Runtime.getRuntime().halt(137);
        }
    }

    public void report() throws IOException {
        List<String> lines = Files.exists(file)
                ? Files.readAllLines(file, StandardCharsets.UTF_8) : Collections.emptyList();
        Set<String> unique = new HashSet<>(lines);
        System.out.printf("장부 %d줄, 거래 %d건, 중복 %d건%n",
                lines.size(), unique.size(), lines.size() - unique.size());
    }
}
