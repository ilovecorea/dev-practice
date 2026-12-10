package com.example.java.ch08;

import java.util.ArrayList;
import java.util.List;

/**
 * 8편 「raw 타입의 형 변환 예외」
 * raw 타입 리스트에는 어떤 객체든 넣을 수 있다. 꺼낸 값을 잘못된 타입으로 형 변환하면 실행 중에 예외가 난다.
 * 글의 코드는 예외로 프로그램이 끝나지만, 여기서는 예외를 잡아 메시지를 출력한다.
 * 이 파일을 컴파일하면 raw 타입 경고가 나온다. 일부러 둔 코드다.
 */
public class RawType {

    public static void main(String[] args) {
        List names = new ArrayList();
        names.add("Kim");
        names.add(42);
        String first = (String) names.get(0);
        System.out.println(first);
        try {
            String second = (String) names.get(1);   // Integer 를 String 으로 바꿀 수 없다
            System.out.println(second);
        } catch (ClassCastException e) {
            System.out.println(e.getMessage());
        }
    }
}
