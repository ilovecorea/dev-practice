package com.example.java.ch05;

/**
 * 5편 「null 언박싱과 예외 메시지」
 * null 이 들어 있는 Integer 를 int 에 대입하면 언박싱 중에 NullPointerException 이 발생한다.
 * 글의 코드는 예외로 프로그램이 끝나지만, 여기서는 예외를 잡아 메시지를 출력한다.
 * Java 8과 11에서 메시지가 어떻게 다른지는 versions/ch05/NullUnboxing 에서 확인한다.
 */
public class NullUnboxing {

    public static void main(String[] args) {
        Integer n = null;
        try {
            int v = n;
            System.out.println(v);
        } catch (NullPointerException e) {
            // Java 17부터는 메시지에 원인이 된 변수 이름이 나온다(변수 이름은 -g 로 컴파일했을 때만 나온다).
            System.out.println(e.getMessage());
        }
    }
}
