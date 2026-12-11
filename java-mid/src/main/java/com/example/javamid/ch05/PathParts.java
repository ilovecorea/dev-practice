package com.example.javamid.ch05;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 중급 5편 "경로 만들기와 나누기" 절.
 * Path 는 경로를 이름 요소의 목록으로 다룬다. 문자열을 직접 자르지 않고 부모 경로와 파일 이름을 구할 수 있다.
 *  - resolve: 경로 뒤에 다른 경로를 잇는다.           - resolveSibling: 같은 폴더의 다른 이름으로 바꾼다.
 *  - normalize: . 과 .. 을 없앤다.                    - relativize: 한 경로에서 다른 경로로 가는 상대 경로를 구한다.
 * 파일을 만들지 않고 경로만 계산한다. 출력의 구분자는 macOS와 Linux 기준(/)이다.
 */
public class PathParts {
    public static void main(String[] args) {
        Path log = Paths.get("data", "logs", "app.log");
        System.out.println(log);
        System.out.println(log.getFileName() + " | " + log.getParent() + " | " + log.getNameCount());
        System.out.println(log.isAbsolute() + " " + log.toAbsolutePath().isAbsolute());
        Path data = Paths.get("data");
        System.out.println(data.resolve("logs/app.log"));
        System.out.println(log.resolveSibling("error.log"));
        System.out.println(Paths.get("data/./logs/../logs/app.log").normalize());
        System.out.println(data.relativize(log));
    }
}
