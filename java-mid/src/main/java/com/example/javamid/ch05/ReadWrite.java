package com.example.javamid.ch05;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 중급 5편 "파일 읽고 쓰기" 절.
 *  - Files.write: 옵션이 없으면 파일을 새로 만들거나 내용을 지우고 쓴다. APPEND 를 넘기면 뒤에 덧붙인다.
 *  - readAllLines: 파일 전체를 List 로 읽는다. 작은 파일에만 쓴다.
 *  - lines: 한 줄씩 읽는 스트림을 반환한다. 파일을 열어 두므로 try-with-resources 로 닫는다.
 *  - newBufferedWriter, newBufferedReader: 큰 파일을 한 줄씩 쓰고 읽는다.
 * 세 줄의 글자는 19개이고 줄바꿈 문자가 1바이트씩 3개라서 파일 크기는 22바이트다(macOS와 Linux 기준).
 */
public class ReadWrite {
    public static void main(String[] args) throws IOException {
        Work.clean();
        try {
            Path dir = Files.createDirectories(Paths.get("work"));
            Path p = dir.resolve("members.txt");
            Files.write(p, Arrays.asList("kim,25", "lee,31"));
            Files.write(p, Arrays.asList("park,28"), StandardOpenOption.APPEND);
            List<String> lines = Files.readAllLines(p);
            System.out.println(lines + " | " + Files.size(p) + " bytes");
            try (Stream<String> s = Files.lines(p)) {
                System.out.println(s.filter(l -> l.startsWith("p")).collect(Collectors.toList()));
            }
            try (BufferedWriter w = Files.newBufferedWriter(dir.resolve("big.txt"))) {
                for (int i = 1; i <= 3; i++) {
                    w.write("line " + i);
                    w.newLine();
                }
            }
            try (BufferedReader r = Files.newBufferedReader(dir.resolve("big.txt"))) {
                String line;
                while ((line = r.readLine()) != null) {
                    System.out.print(line + "; ");
                }
                System.out.println();
            }
        } finally {
            Work.clean();
        }
    }
}
