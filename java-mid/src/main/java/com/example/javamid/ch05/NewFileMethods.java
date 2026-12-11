package com.example.javamid.ch05;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 중급 5편 "Java 8 이후 추가된 메서드" 절.
 *  - Path.of, Files.writeString, Files.readString (Java 11): 파일 전체를 문자열 하나로 읽고 쓴다.
 *    문자열은 9자이지만 UTF-8로 저장해 19바이트다(한글 다섯 글자 15바이트, 공백과 줄바꿈 4바이트).
 *  - Files.mismatch (Java 12, LTS 기준 Java 17): 처음으로 다른 바이트의 위치를 반환하고, 같으면 -1을 반환한다.
 *  - Path.resolve(이름, 이름...) (Java 22), Reader.readAllLines (Java 25): LTS 기준 Java 25부터 쓸 수 있다.
 * 버전별 결과는 versions/ch05/ReadString, Mismatch, ResolveMany 에 있다.
 */
public class NewFileMethods {
    public static void main(String[] args) throws IOException {
        Work.clean();
        try {
            // Java 11
            Path p = Path.of("work", "note.txt");
            Files.createDirectories(p.getParent());
            Files.writeString(p, "첫 줄\n둘째 줄\n");
            String text = Files.readString(p);
            System.out.println(text.lines().count() + "줄, " + text.length() + "자, " + Files.size(p) + " bytes");

            // Java 17
            Path dir = Files.createDirectories(Path.of("work"));
            Path a = Files.writeString(dir.resolve("v1.txt"), "hello world");
            Path b = Files.writeString(dir.resolve("v2.txt"), "hello java");
            Path c = Files.writeString(dir.resolve("v3.txt"), "hello world");
            System.out.println(Files.mismatch(a, b) + " " + Files.mismatch(a, c));

            // Java 25
            Path log = Path.of("work").resolve("data", "logs", "app.log");
            System.out.println(log);
            Files.createDirectories(log.getParent());
            Files.writeString(log, "a\nb\nc\n");
            try (Reader r = Files.newBufferedReader(log)) {
                System.out.println(r.readAllLines());
            }
        } finally {
            Work.clean();
        }
    }
}
