package com.example.java.ch08;

/**
 * 8편 「배열과 제네릭의 차이」
 * String[] 은 Object[] 의 하위 타입이라서 아래 코드가 컴파일된다.
 * 하지만 실행하면 JVM 이 배열의 실제 타입을 검사해 ArrayStoreException 을 던진다.
 * 글의 코드는 예외로 프로그램이 끝나지만, 여기서는 예외를 잡아 출력한다.
 */
public class ArrayCovariance {

    public static void main(String[] args) {
        Object[] objects = new String[2];
        objects[0] = "Kim";
        try {
            objects[1] = 42;
        } catch (ArrayStoreException e) {
            System.out.println(e);
        }
    }
}
