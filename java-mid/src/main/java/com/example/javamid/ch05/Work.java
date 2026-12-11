package com.example.javamid.ch05;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 중급 5편 예제가 함께 쓰는 도우미. 글에는 없다.
 * 글의 예제는 현재 폴더 아래 work 폴더에 파일을 만든다. 예제를 여러 번 실행해도 결과가 같도록,
 * 예제마다 시작할 때와 끝날 때 work 폴더를 통째로 지운다.
 */
final class Work {
    private Work() {
    }

    /** 현재 폴더 아래 work 폴더와 그 안의 파일을 모두 지운다. 폴더가 없으면 아무 일도 하지 않는다. */
    static void clean() {
        Path dir = Paths.get("work");
        if (!Files.exists(dir)) {
            return;
        }
        try (Stream<Path> s = Files.walk(dir)) {
            // 안쪽 파일부터 지워야 하므로 경로를 역순으로 정렬한다.
            List<Path> all = s.sorted(Comparator.reverseOrder()).collect(Collectors.toList());
            for (Path p : all) {
                Files.delete(p);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
