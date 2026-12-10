package com.example.java.ch07;

/**
 * 7편 「permits와 하위 타입의 수식어」
 * permits 에 적은 하위 타입에는 final, sealed, non-sealed 가운데 하나를 붙인다.
 * record 는 암시적으로 final 이다. Polygon 은 non-sealed 라서 Triangle 이 자유롭게 상속한다.
 */
public class SealedPermits {

    sealed interface Shape permits Circle, Square, Polygon {}

    record Circle(double r) implements Shape {}

    record Square(double side) implements Shape {}

    non-sealed static class Polygon implements Shape {}

    static class Triangle extends Polygon {}

    public static void main(String[] args) {
        Shape[] shapes = { new Circle(1), new Square(2), new Polygon(), new Triangle() };
        for (Shape s : shapes) {
            System.out.println(s.getClass().getSimpleName());
        }
    }
}
