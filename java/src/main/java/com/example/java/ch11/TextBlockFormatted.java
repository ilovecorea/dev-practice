package com.example.java.ch11;

/**
 * 11편 「값 삽입」
 * 텍스트 블록에는 문자열 보간 문법이 없다. formatted 메서드로 값을 넣는다.
 */
public class TextBlockFormatted {

    public static void main(String[] args) {
        String msg = """
                name: %s
                age: %d
                """.formatted("Kim", 30);
        System.out.print(msg);
    }
}
