package com.example.javamid.ch01;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * 중급 1편 "함수 합성" 절.
 * Comparator 의 comparing, reversed, thenComparing 으로 정렬 기준을 잇는다.
 * 회원을 나이가 많은 순서로 정렬하고, 나이가 같으면 이름 순서로 정렬한다.
 */
public class ComparatorCompose {
    /** 이름과 나이를 저장하는 회원. 글에는 선언이 없어 출력 모양(Lee(30))에 맞춰 만들었다. */
    static class Member {
        private final String name;
        private final int age;

        Member(String name, int age) {
            this.name = name;
            this.age = age;
        }

        String name() {
            return name;
        }

        int age() {
            return age;
        }

        @Override
        public String toString() {
            return name + "(" + age + ")";
        }
    }

    public static void main(String[] args) {
        List<Member> members = new ArrayList<>(Arrays.asList(
            new Member("Lee", 30), new Member("Kim", 25), new Member("Park", 30)));
        members.sort(Comparator.comparing(Member::age).reversed().thenComparing(Member::name));
        System.out.println(members);
    }
}
