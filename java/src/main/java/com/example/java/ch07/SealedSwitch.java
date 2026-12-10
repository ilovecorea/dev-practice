package com.example.java.ch07;

/**
 * 7편 「sealed 타입과 switch」
 * Java 21부터는 switch 에서 sealed 타입의 하위 타입을 모두 처리하면 default 를 생략할 수 있다.
 * 하나라도 빠뜨리면 컴파일 오류가 난다(errors/ch07/SwMissing.java).
 */
public class SealedSwitch {

    sealed interface Shape permits Circle, Square {}

    record Circle(double r) implements Shape {}

    record Square(double side) implements Shape {}

    static double area(Shape s) {
        return switch (s) {
            case Circle c -> Math.PI * c.r() * c.r();
            case Square q -> q.side() * q.side();
        };
    }

    public static void main(String[] args) {
        System.out.println(area(new Circle(1)));
        System.out.println(area(new Square(2)));
    }
}
