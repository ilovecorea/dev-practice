package com.example.java.ch08;

import java.util.ArrayList;
import java.util.List;

/**
 * 8편 「instanceof의 타입 인수」
 * list 의 타입이 List<String> 이므로, list 가 ArrayList 라면 타입 인수도 String 일 수밖에 없다.
 * 이렇게 결과가 정해지는 경우에만 Java 17부터 instanceof 에 타입 인수를 적을 수 있다.
 */
public class InstanceofTypeArgument {

    public static void main(String[] args) {
        List<String> list = new ArrayList<>();
        if (list instanceof ArrayList<String>) {
            System.out.println("ArrayList");
        }
    }
}
