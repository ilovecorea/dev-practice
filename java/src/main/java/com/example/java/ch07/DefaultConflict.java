package com.example.java.ch07;

/**
 * 7편 「default 메서드의 충돌」
 * Walker 와 Swimmer 에 같은 default 메서드 move 가 있으므로, Duck 은 move 를 반드시 재정의해야 한다.
 * 재정의하지 않았을 때의 컴파일 오류는 errors/ch07/Diamond2.java 에서 확인한다.
 */
public class DefaultConflict {

    interface Walker {
        default String move() { return "walk"; }
    }

    interface Swimmer {
        default String move() { return "swim"; }
    }

    static class Duck implements Walker, Swimmer {
        @Override
        public String move() {
            // 인터페이스 이름을 붙여 특정 인터페이스의 default 메서드를 호출한다.
            return Walker.super.move() + "+" + Swimmer.super.move();
        }
    }

    public static void main(String[] args) {
        System.out.println(new Duck().move()); // walk+swim
    }
}
