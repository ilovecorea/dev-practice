package com.example.java.ch11;

/**
 * 11편 「텍스트 블록」
 * Java 8 방식으로 이어 붙인 문자열과 텍스트 블록으로 적은 문자열은 같다.
 */
public class TextBlock {

    public static void main(String[] args) {
        String old = "{\n" +
                     "  \"name\": \"Kim\",\n" +
                     "  \"age\": 30\n" +
                     "}\n";

        String json = """
                {
                  "name": "Kim",
                  "age": 30
                }
                """;
        System.out.print(json);
        System.out.println(json.equals("{\n  \"name\": \"Kim\",\n  \"age\": 30\n}\n"));
        System.out.println(json.equals(old));
    }
}
