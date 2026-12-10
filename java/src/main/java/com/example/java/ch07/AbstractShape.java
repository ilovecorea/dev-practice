package com.example.java.ch07;

/**
 * 7편 「추상 클래스와 메서드 재정의」
 * 변수의 타입은 모두 Shape 이지만, 실제 객체의 클래스가 재정의한 메서드가 있으면 그 메서드가 호출된다.
 * Circle 은 describe 를 재정의하지 않았으므로 Shape 의 describe 가 실행된다.
 */
public class AbstractShape {

    abstract static class Shape {
        private final String name;

        Shape(String name) {
            this.name = name;
        }

        abstract double area();   // 하위 클래스가 반드시 구현할 메서드

        String describe() {
            return name + " area=" + area();
        }
    }

    static class Circle extends Shape {
        private final double r;

        Circle(double r) {
            super("circle");      // 상위 클래스의 생성자 호출
            this.r = r;
        }

        @Override
        double area() {
            return Math.PI * r * r;
        }
    }

    static class Square extends Shape {
        private final double side;

        Square(double side) {
            super("square");
            this.side = side;
        }

        @Override
        double area() {
            return side * side;
        }

        @Override
        String describe() {
            return "[" + super.describe() + "]";   // 상위 클래스의 describe 호출
        }
    }

    public static void main(String[] args) {
        Shape[] shapes = { new Circle(1), new Square(2) };
        for (Shape s : shapes) {
            System.out.println(s.describe());
        }
    }
}
