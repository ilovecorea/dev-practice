package com.example.javamid;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import javax.tools.JavaCompiler;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.io.TempDir;

/**
 * errors/ 폴더의 소스 파일을 컴파일해, 블로그 글에 실린 컴파일 오류나 경고가 그대로 나오는지 확인한다.
 * 이 파일들은 일부러 오류를 내는 코드라서 빌드에 넣지 않고, 테스트가 컴파일러를 직접 불러 컴파일한다.
 *
 * <p>소스 파일 옆의 "이름.expected" 파일에 기대하는 메시지를 한 줄에 하나씩 적는다.
 * <ul>
 *   <li>"# options: -Xlint:all" 줄은 컴파일러 옵션이다.</li>
 *   <li>"# result: ok" 줄이 있으면 컴파일에 성공해야 한다(경고만 확인하는 예제).</li>
 *   <li>그 밖의 "#" 줄은 설명이다.</li>
 * </ul>
 */
class CompileErrorTest {

    @TempDir
    Path classes;

    @TestFactory
    Stream<DynamicTest> 컴파일_오류() throws Exception {
        Path root = Path.of("errors");
        List<Path> sources;
        try (Stream<Path> walk = Files.walk(root)) {
            sources = walk.filter(p -> p.toString().endsWith(".java")).sorted().toList();
        }
        return sources.stream().map(source -> DynamicTest.dynamicTest(
                root.relativize(source).toString(), () -> check(source)));
    }

    private void check(Path source) throws Exception {
        Path expectedFile = Path.of(source.toString().replace(".java", ".expected"));
        List<String> expected = new ArrayList<>();
        List<String> options = new ArrayList<>(List.of("-d", classes.toString(), "-proc:none"));
        boolean shouldCompile = false;
        for (String line : Files.readAllLines(expectedFile)) {
            if (line.startsWith("# options:")) {
                options.addAll(List.of(line.substring("# options:".length()).strip().split("\\s+")));
            } else if (line.strip().equals("# result: ok")) {
                shouldCompile = true;
            } else if (!line.isBlank() && !line.startsWith("#")) {
                expected.add(line.strip());
            }
        }

        // 진단 수신기를 넘기지 않으면 컴파일러가 javac 명령과 같은 모양으로 메시지를 적는다.
        // 그래야 글에 실린 "error: ..." 줄, "[unchecked]" 같은 표시, CAP#1 같은 이름과 그대로 비교할 수 있다.
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        StringWriter output = new StringWriter();
        boolean compiled;
        try (StandardJavaFileManager files =
                     compiler.getStandardFileManager(null, Locale.ENGLISH, StandardCharsets.UTF_8)) {
            JavaCompiler.CompilationTask task = compiler.getTask(output, files, null, options, null,
                    files.getJavaFileObjects(source));
            task.setLocale(Locale.ENGLISH);
            compiled = task.call();
        }
        String messages = output.toString();

        assertEquals(shouldCompile, compiled, "컴파일 결과가 기대와 다릅니다:\n" + messages);
        for (String line : expected) {
            assertTrue(messages.contains(line),
                    "기대한 메시지가 없습니다: " + line + "\n실제 출력:\n" + messages);
        }
    }
}
