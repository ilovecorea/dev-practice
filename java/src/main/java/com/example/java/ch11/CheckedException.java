package com.example.java.ch11;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

/**
 * 11편 「검사 예외와 비검사 예외」
 * Files.readString 은 검사 예외 IOException 을 던지므로 try 와 catch 로 감싸야 컴파일된다.
 * 하위 클래스인 NoSuchFileException 을 먼저 적는다. 둘째 try 는 catch 하나로 예외 두 종류를 받는다.
 */
public class CheckedException {

    static int parse(String text) {
        return Integer.parseInt(text);   // 비검사 예외 NumberFormatException 을 던질 수 있다
    }

    public static void main(String[] args) {
        try {
            System.out.println(Files.readString(Path.of("none.txt")));
        } catch (NoSuchFileException e) {
            System.out.println("no file: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("io: " + e);
        }
        try {
            parse("abc");
        } catch (NumberFormatException | NullPointerException e) {
            System.out.println("bad number: " + e.getMessage());
        }
    }
}
