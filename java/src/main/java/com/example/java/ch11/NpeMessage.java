package com.example.java.ch11;

/**
 * 11편 「NullPointerException 메시지」
 * Java 17부터는 메시지에 null 이었던 변수나 필드의 이름이 나온다.
 * Gradle 과 Maven 은 -g 로 컴파일하므로 지역 변수 이름 user 가 메시지에 나온다.
 * -g 없이 컴파일하면 "<local1>.address" 로 나온다(versions/ch11/NpeMessage).
 * 글의 코드는 예외로 프로그램이 끝나지만, 여기서는 예외를 잡아 메시지를 출력한다.
 */
public class NpeMessage {

    static class Address { String city; }
    static class User { Address address; }

    public static void main(String[] args) {
        User user = new User();
        try {
            System.out.println(user.address.city.length());
        } catch (NullPointerException e) {
            System.out.println(e.getMessage());
        }
    }
}
