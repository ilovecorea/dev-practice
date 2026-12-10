package com.example.java.ch06;

import java.util.HashSet;
import java.util.List;

/**
 * 6편 「생성자와 this」, 「데이터 클래스의 equals, hashCode, toString」
 * equals 와 hashCode 를 작성하지 않은 클래스는 필드 값이 같아도 다른 객체로 판단된다.
 * toString 도 클래스 이름과 해시 코드만 출력한다.
 */
public class PointClassDemo {

    static class Point {
        private final int x;
        private final int y;

        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        Point() {
            this(0, 0);   // 다른 생성자 호출
        }
    }

    public static void main(String[] args) {
        Point a = new Point(1, 2);
        Point b = new Point(1, 2);
        System.out.println(a.equals(b));                  // false
        System.out.println(a.hashCode() == b.hashCode()); // false
        // 글의 코드는 System.out.println(a) 로 "Point@2b2fa4f7" 을 출력한다.
        // @ 뒤의 해시 코드는 실행할 때마다 달라지므로, 여기서는 모양만 확인한다.
        System.out.println(a.toString().matches(".*Point@[0-9a-f]+"));

        // equals 와 hashCode 가 없으면 HashSet 도 두 객체를 다른 값으로 보고 둘 다 담는다.
        System.out.println(new HashSet<>(List.of(a, b)).size()); // 2
        Point origin = new Point();                              // 매개변수 없는 생성자는 this(0, 0) 을 호출한다
    }
}
