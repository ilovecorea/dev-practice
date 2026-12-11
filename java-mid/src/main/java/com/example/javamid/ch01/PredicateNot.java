package com.example.javamid.ch01;

import java.util.function.Predicate;

/**
 * 중급 1편 "함수 합성" 절. Java 11의 Predicate.not.
 * Java 8에서는 메서드 참조를 Predicate 로 형 변환한 뒤 negate 를 호출해야 했다.
 * 두 Predicate 는 모두 빈 문자열이 아닐 때 true 를 반환한다.
 * Java 8에서는 Predicate.not 이 없어 컴파일되지 않는다(versions/ch01/PredicateNot).
 */
public class PredicateNot {
    public static void main(String[] args) {
        Predicate<String> notEmpty8 = ((Predicate<String>) String::isEmpty).negate();
        Predicate<String> notEmpty = Predicate.not(String::isEmpty);
        System.out.println(notEmpty8.test("a") + " " + notEmpty.test("a") + " " + notEmpty.test(""));
    }
}
