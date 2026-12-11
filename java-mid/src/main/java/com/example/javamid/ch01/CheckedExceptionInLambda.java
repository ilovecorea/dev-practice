package com.example.javamid.ch01;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Function;

/**
 * 중급 1편 "람다식과 검사 예외" 절.
 * Function 의 apply 에는 throws 선언이 없으므로, 람다식 본문에서 발생한 IOException 은 본문 안에서 처리해야 한다.
 * 여기서는 IOException 을 비검사 예외인 UncheckedIOException 으로 바꿔 던진다.
 * try-catch 없이 적었을 때의 컴파일 오류는 errors/ch01/CheckedInLambda.java 에 있다.
 * 글에는 람다식 선언만 있다. 아래에서 임시 파일을 읽고, 없는 파일을 읽어 예외가 바뀌는지 확인하는 부분은 실습용으로 더한 것이다.
 */
public class CheckedExceptionInLambda {
    public static void main(String[] args) throws IOException {
        Function<Path, String> read = p -> {
            try {
                return new String(Files.readAllBytes(p));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        };

        Path file = Files.createTempFile("lambda", ".txt");
        try {
            Files.write(file, "hello".getBytes());
            System.out.println(read.apply(file));
        } finally {
            Files.delete(file);
        }
        try {
            read.apply(file);   // 방금 지운 파일이라 IOException 이 발생한다.
        } catch (UncheckedIOException e) {
            System.out.println(e.getClass().getSimpleName() + " <- " + e.getCause().getClass().getSimpleName());
        }
    }
}
