package com.example.java.ch11;

/**
 * 11편 「들여쓰기 처리」
 * 컴파일러는 모든 줄에 공통으로 있는 앞쪽 공백을 지운다. 닫는 따옴표의 위치도 계산에 들어간다.
 * b 는 닫는 따옴표가 내용보다 4칸 왼쪽에 있어 줄마다 공백 4개가 남는다.
 * c 는 닫는 따옴표를 마지막 줄 끝에 붙여서 문자열 끝에 줄바꿈이 없다.
 */
public class TextBlockIndent {

    public static void main(String[] args) {
        String b = """
                SELECT *
                  FROM users
            """;
        String c = """
                SELECT *
                  FROM users""";

        System.out.println("[b]");
        System.out.print(b);
        System.out.println("[c]");
        System.out.println(c + "|");   // | 는 문자열 바로 뒤에 붙여 출력한 글자다
    }
}
