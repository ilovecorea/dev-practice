package com.example.javamid.ch05;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 중급 5편 "디렉터리 탐색" 절.
 *  - list: 바로 아래 항목만 반환한다.
 *  - walk: 시작 폴더 자신(빈 문자열로 출력된다)과 모든 하위 항목을 반환한다.
 *  - find: 경로와 파일 속성을 조건 함수에 넘긴다. 파일 종류나 크기로도 걸러 낼 수 있다.
 * 같은 폴더 안 항목의 반환 순서는 정해져 있지 않아 sorted 로 정렬해 출력한다.
 * 마지막에는 walk 의 결과를 역순으로 정렬해 안쪽 파일부터 지운다.
 */
public class Walk {
    public static void main(String[] args) throws IOException {
        Work.clean();
        try {
            Path root = Paths.get("work", "project");
            Files.createDirectories(root.resolve("src/main"));
            Files.createDirectories(root.resolve("docs"));
            for (String f : new String[]{"src/main/App.java", "src/main/Util.java", "docs/guide.md", "README.md"}) {
                Files.write(root.resolve(f), Arrays.asList("x"));
            }
            try (Stream<Path> s = Files.list(root)) {
                System.out.println(s.map(p -> root.relativize(p).toString()).sorted().collect(Collectors.toList()));
            }
            try (Stream<Path> s = Files.walk(root)) {
                System.out.println(s.map(p -> root.relativize(p).toString()).sorted().collect(Collectors.toList()));
            }
            try (Stream<Path> s = Files.find(root, Integer.MAX_VALUE, (p, attr) -> attr.isRegularFile() && p.toString().endsWith(".java"))) {
                System.out.println(s.map(p -> root.relativize(p).toString()).sorted().collect(Collectors.toList()));
            }
            try (Stream<Path> s = Files.walk(root)) {
                List<Path> all = s.sorted(Comparator.reverseOrder()).collect(Collectors.toList());
                for (Path p : all) {
                    Files.delete(p);
                }
            }
            System.out.println(Files.exists(root));
        } finally {
            Work.clean();
        }
    }
}
