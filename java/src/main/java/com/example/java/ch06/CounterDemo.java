package com.example.java.ch06;

/**
 * 6편 「클래스 선언」
 * Counter 에는 필드 두 개, 생성자 하나, 메서드 두 개가 있다.
 * value 는 객체마다 따로 있고, static 필드 created 는 모든 객체가 함께 쓴다.
 */
public class CounterDemo {

    public static class Counter {
        static int created = 0;   // 클래스 하나에 하나만 있는 필드
        private int value;        // 객체마다 따로 있는 필드

        Counter() {               // 생성자
            created++;
        }

        void increase() {         // 메서드
            value++;
        }

        int value() {
            return value;
        }
    }

    public static void main(String[] args) {
        var c1 = new Counter();
        var c2 = new Counter();
        c1.increase();
        c1.increase();
        c2.increase();
        System.out.println(c1.value() + " " + c2.value() + " " + Counter.created); // 2 1 2
    }
}
