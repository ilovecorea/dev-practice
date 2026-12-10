package com.example.java.ch11;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;

/**
 * 11편 「기존 리소스 변수」
 * Java 11부터는 try 앞에서 만든 리소스 변수를 괄호에 이름만 적어 쓸 수 있다.
 */
public class ExistingResourceVariable {

    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new StringReader("line1\nline2"));
        try (reader) {
            System.out.println(reader.readLine());
        }
    }
}
