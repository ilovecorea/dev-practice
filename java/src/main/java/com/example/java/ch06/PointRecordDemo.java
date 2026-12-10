package com.example.java.ch06;

import java.util.HashSet;
import java.util.List;

/**
 * 6편 「record로 데이터 클래스 선언하기」
 * record 로 선언하면 컴파일러가 필드, 생성자, 접근 메서드, equals, hashCode, toString 을 생성한다.
 * 앞에서 30줄 가까이 작성한 Point 클래스가 한 줄이 된다.
 */
public class PointRecordDemo {

    record Point(int x, int y) {}

    public static void main(String[] args) {
        Point a = new Point(1, 2);
        Point b = new Point(1, 2);
        System.out.println(a.equals(b));                  // true
        System.out.println(a.hashCode() == b.hashCode()); // true
        System.out.println(a);                            // Point[x=1, y=2]
        System.out.println(a.x() + ", " + a.y());         // 1, 2
        System.out.println(new HashSet<>(List.of(a, b)).size()); // 1
    }
}
