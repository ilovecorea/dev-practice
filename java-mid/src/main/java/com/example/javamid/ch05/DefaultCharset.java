package com.example.javamid.ch05;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 중급 5편 "기본 문자 집합" 절.
 * Java 18부터 기본 문자 집합이 UTF-8이다(JEP 400). FileReader 처럼 기본 문자 집합을 쓰는 API도 UTF-8로 읽는다.
 * Files.readAllLines 는 버전과 locale 에 상관없이 UTF-8로 읽는다.
 * 첫 줄의 native 값은 운영체제의 locale 에 따라 달라서, 테스트는 이 줄의 모양만 확인한다.
 * locale 이 UTF-8이 아닌 서버에서 Java 17과 21의 결과가 달라지는 것은 versions/ch05/Charset 에서 확인한다.
 */
public class DefaultCharset {
    public static void main(String[] args) throws IOException {
        Work.clean();
        try {
            Path p = Files.createDirectories(Paths.get("work")).resolve("hello.txt");
            String hello = "안녕하세요";
            Files.write(p, hello.getBytes(StandardCharsets.UTF_8));
            System.out.println("default=" + Charset.defaultCharset() + " native=" + System.getProperty("native.encoding"));
            try (BufferedReader r = new BufferedReader(new FileReader(p.toFile()))) {
                String s = r.readLine();
                System.out.println("FileReader: " + hello.equals(s) + ", length=" + s.length());
            }
            String s2 = Files.readAllLines(p).get(0);
            System.out.println("Files.readAllLines: " + hello.equals(s2) + ", length=" + s2.length());
        } finally {
            Work.clean();
        }
    }
}
