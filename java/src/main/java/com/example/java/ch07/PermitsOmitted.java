package com.example.java.ch07;

import java.util.Arrays;

/**
 * 7편 「permits 생략과 하위 타입의 위치」
 * sealed 타입과 하위 타입을 한 소스 파일에 선언하면 permits 를 생략할 수 있다.
 * 글은 패키지 없는 파일로 실행해 "[class Circle, class Square]" 를 출력한다.
 * 여기서는 클래스가 패키지와 바깥 클래스 안에 있어 이름이 길어지므로, 짧은 이름만 출력한다.
 * 글과 같은 출력은 versions/ch07/PermitsOmitted 에서 확인한다.
 */
public class PermitsOmitted {

    sealed interface Shape {}

    record Circle(double r) implements Shape {}

    record Square(double side) implements Shape {}

    public static void main(String[] args) {
        System.out.println(Arrays.stream(Shape.class.getPermittedSubclasses())
                .map(Class::getSimpleName)
                .toList());
    }
}
