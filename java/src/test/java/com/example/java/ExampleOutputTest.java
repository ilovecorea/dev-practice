package com.example.java;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

/**
 * 예제마다 main 을 실행해, 출력이 블로그 글에 실린 출력과 같은지 확인한다.
 * 기대 출력은 src/test/resources/expected/chNN/예제이름.txt 에 있다.
 * 기대 출력 파일 하나가 테스트 하나다.
 */
class ExampleOutputTest {

    @TestFactory
    Stream<DynamicTest> 예제_출력() throws Exception {
        Path root = Path.of(ExampleOutputTest.class.getResource("/expected").toURI());
        List<Path> files;
        try (Stream<Path> walk = Files.walk(root)) {
            files = walk.filter(p -> p.toString().endsWith(".txt")).sorted().toList();
        }
        return files.stream().map(file -> {
            // expected/ch05/CharArithmetic.txt -> ch05.CharArithmetic
            String chapter = file.getParent().getFileName().toString();
            String name = file.getFileName().toString().replace(".txt", "");
            return DynamicTest.dynamicTest(chapter + "." + name, () ->
                    assertEquals(Files.readString(file).strip(), run(chapter, name).strip()));
        });
    }

    /** 예제 클래스의 main 을 실행하고 표준 출력에 쓴 내용을 돌려준다. */
    private static String run(String chapter, String name) throws Exception {
        Method main = Class.forName("com.example.java." + chapter + "." + name).getMethod("main", String[].class);
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (PrintStream capture = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            main.invoke(null, (Object) new String[0]);
        } finally {
            System.setOut(original);
        }
        // 줄 끝 공백과 줄바꿈 문자의 차이는 비교하지 않는다.
        return buffer.toString(StandardCharsets.UTF_8).lines().map(String::stripTrailing)
                .reduce((a, b) -> a + "\n" + b).orElse("");
    }
}
