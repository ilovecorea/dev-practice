package com.example.java.ch10;

/**
 * 10편 「이름 없는 변수와 패턴」
 * Java 25부터는 쓰지 않는 구성 요소와 변수를 _ 로 적을 수 있다.
 */
public class UnnamedPattern {

    sealed interface Shape permits Circle, Rect {}
    record Point(int x, int y) {}
    record Circle(Point center, int r) implements Shape {}
    record Rect(Point topLeft, Point bottomRight) implements Shape {}

    static String radius(Shape s) {
        return switch (s) {
            case Circle(_, var r) -> "r=" + r;   // 중심 좌표 자리에는 어떤 값이 와도 맞는다
            case Rect _ -> "no radius";          // 값을 변수에 담지 않는다
        };
    }

    static int parse(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException _) {
            return 0;
        }
    }

    public static void main(String[] args) {
        System.out.println(radius(new Circle(new Point(1, 2), 5)) + ", "
                + radius(new Rect(new Point(0, 0), new Point(4, 3))));
        System.out.println(parse("42") + " " + parse("x"));
    }
}
