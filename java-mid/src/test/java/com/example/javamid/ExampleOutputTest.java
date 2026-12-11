package com.example.javamid;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

/**
 * 예제마다 main 을 실행해, 출력이 블로그 글에 실린 출력과 같은지 확인한다.
 * 기대 출력은 src/test/resources/expected/chNN/예제이름.txt 에 있다.
 * 기대 출력 파일 하나가 테스트 하나다.
 *
 * <p>스레드 이름, 걸린 시간처럼 실행할 때마다 달라지는 줄은 기대 파일에 이렇게 적는다.
 * <ul>
 *   <li>"re:" 로 시작하는 줄은 정규식이다. 같은 자리의 실제 출력 줄 전체가 이 정규식과 맞아야 한다.</li>
 *   <li>첫 줄이 "#unordered" 이면 줄의 순서를 보지 않는다. 여러 스레드가 출력해 순서가 바뀌는 예제에 쓴다.
 *       기대한 줄마다 맞는 실제 출력 줄이 하나씩 있어야 하고, 줄 수도 같아야 한다.</li>
 * </ul>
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
            // expected/ch01/LambdaSyntax.txt -> ch01.LambdaSyntax
            String chapter = file.getParent().getFileName().toString();
            String name = file.getFileName().toString().replace(".txt", "");
            return DynamicTest.dynamicTest(chapter + "." + name, () ->
                    check(Files.readString(file).strip(), run(chapter, name).strip()));
        });
    }

    /** 기대 출력과 실제 출력을 비교한다. */
    private static void check(String expected, String actual) {
        List<String> want = new ArrayList<>(expected.lines().toList());
        List<String> got = new ArrayList<>(actual.lines().toList());
        if (!want.isEmpty() && want.get(0).equals("#unordered")) {
            want.remove(0);
            assertEquals(want.size(), got.size(), "출력 줄 수가 다릅니다. 실제 출력:\n" + actual);
            for (String line : want) {
                int found = -1;
                for (int i = 0; i < got.size() && found < 0; i++) {
                    if (matches(line, got.get(i))) {
                        found = i;
                    }
                }
                assertTrue(found >= 0, "기대한 줄이 없습니다: " + line + "\n실제 출력:\n" + actual);
                got.remove(found);
            }
            return;
        }
        // 정규식 줄이 맞으면 실제 출력 줄을 기대 줄로 바꿔 놓고, 전체를 한 번에 비교한다.
        // 이렇게 하면 다른 줄이 있을 때 어느 줄이 다른지 그대로 보인다.
        for (int i = 0; i < want.size() && i < got.size(); i++) {
            if (want.get(i).startsWith("re:") && matches(want.get(i), got.get(i))) {
                got.set(i, want.get(i));
            }
        }
        assertEquals(String.join("\n", want), String.join("\n", got));
    }

    private static boolean matches(String expectedLine, String actualLine) {
        if (expectedLine.startsWith("re:")) {
            return actualLine.matches(expectedLine.substring(3));
        }
        return expectedLine.equals(actualLine);
    }

    /** 예제 클래스의 main 을 실행하고 표준 출력에 쓴 내용을 돌려준다. */
    private static String run(String chapter, String name) throws Exception {
        Method main = Class.forName("com.example.javamid." + chapter + "." + name).getMethod("main", String[].class);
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
