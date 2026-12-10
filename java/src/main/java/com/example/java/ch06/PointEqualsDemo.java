package com.example.java.ch06;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

/**
 * 6편 「데이터 클래스의 equals, hashCode, toString」
 * Java 8에서는 데이터 클래스마다 equals, hashCode, toString 을 직접 작성했다.
 * 필드를 추가할 때 세 메서드를 함께 고치지 않으면 새 필드가 비교에서 빠진다.
 */
public class PointEqualsDemo {

    static class Point {
        private final int x;
        private final int y;

        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Point)) return false;
            Point p = (Point) o;
            return x == p.x && y == p.y;
        }

        @Override
        public int hashCode() {
            return Objects.hash(x, y);
        }

        @Override
        public String toString() {
            return "Point[x=" + x + ", y=" + y + "]";
        }
    }

    public static void main(String[] args) {
        Point a = new Point(1, 2);
        Point b = new Point(1, 2);
        System.out.println(a.equals(b));                  // true
        System.out.println(a.hashCode() == b.hashCode()); // true
        System.out.println(a);                            // Point[x=1, y=2]
        System.out.println(new HashSet<>(List.of(a, b)).size()); // 1
    }
}
