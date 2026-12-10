package com.example.java.ch10;

/**
 * 10편 「record 패턴」
 * Java 17 방식(타입 패턴 뒤에 접근 메서드 호출)과 Java 21의 record 패턴으로 같은 일을 한다.
 * record 패턴은 record 값을 구성 요소별로 분해해 변수에 담는다.
 */
public class RecordPattern {

    sealed interface Shape permits Circle, Rect {}
    record Point(int x, int y) {}
    record Circle(Point center, int r) implements Shape {}
    record Rect(Point topLeft, Point bottomRight) implements Shape {}

    static String describeOld(Shape s) {
        if (s instanceof Circle c) {
            return "Circle at (" + c.center().x() + ", " + c.center().y() + ") r=" + c.r();
        } else if (s instanceof Rect r) {
            int w = r.bottomRight().x() - r.topLeft().x();
            int h = r.bottomRight().y() - r.topLeft().y();
            return "Rect area " + w * h;
        }
        throw new IllegalArgumentException();
    }

    static String describe(Shape s) {
        return switch (s) {
            case Circle(Point(var x, var y), var r) -> "Circle at (" + x + ", " + y + ") r=" + r;
            case Rect(Point(int x1, int y1), Point(int x2, int y2)) -> "Rect area " + (x2 - x1) * (y2 - y1);
        };
    }

    public static void main(String[] args) {
        Shape circle = new Circle(new Point(1, 2), 5);
        Shape rect = new Rect(new Point(0, 0), new Point(4, 3));

        // Java 17 방식
        System.out.println(describeOld(circle));
        System.out.println(describeOld(rect));

        // record 패턴
        System.out.println(describe(circle));
        System.out.println(describe(rect));

        // instanceof 에도 record 패턴을 쓸 수 있다.
        Object o = new Point(3, 4);
        if (o instanceof Point(int x, int y)) {
            System.out.println("Point sum " + (x + y));
        }
    }
}
