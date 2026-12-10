package com.example.java.ch11;

/**
 * 11편 「줄 이어 쓰기와 공백 유지」
 * 줄 끝의 \ 는 줄바꿈 없이 다음 줄을 이어 쓰고, \s 는 공백 하나를 남긴다.
 */
public class TextBlockEscapes {

    public static void main(String[] args) {
        String oneLine = """
                SELECT id, name \
                FROM users \
                WHERE id = ?\
                """;
        String pad = """
                red  \s
                green\s
                """;
        System.out.println("[" + oneLine + "]");
        pad.lines().forEach(l -> System.out.println("[" + l + "]"));
    }
}
