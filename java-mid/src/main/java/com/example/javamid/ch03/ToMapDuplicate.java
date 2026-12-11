package com.example.javamid.ch03;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * 중급 3편 "toMap의 중복 키" 절.
 * Collectors.toMap 은 키가 중복되면 IllegalStateException 을 던진다. dev 팀에 회원이 두 명이라 키가 겹친다.
 * 키가 겹칠 수 있으면 세 번째 인자로 병합 함수를 넘긴다. (a, b) -> a 는 먼저 나온 값을 남긴다.
 * Java 8의 메시지는 "Duplicate key Kim" 으로, 키가 아니라 먼저 들어간 값이 나온다(versions/ch03/ToMapDup).
 */
public class ToMapDuplicate {
    /** 이름, 팀, 나이를 저장하는 회원. */
    static class Member {
        private final String name;
        private final String team;
        private final int age;

        Member(String name, String team, int age) {
            this.name = name;
            this.team = team;
            this.age = age;
        }

        String getName() { return name; }
        String getTeam() { return team; }
        int getAge() { return age; }
    }

    /** "결과 모으기" 절의 예제가 함께 쓰는 회원 다섯 명. */
    static final List<Member> members = Arrays.asList(
        new Member("Kim", "dev", 31), new Member("Lee", "ops", 27),
        new Member("Park", "dev", 24), new Member("Choi", "ops", 35), new Member("Seo", "qa", 29));

    public static void main(String[] args) {
        try {
            members.stream().collect(Collectors.toMap(Member::getTeam, Member::getName));
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }
        Map<String, String> firstByTeam = members.stream()
            .collect(Collectors.toMap(Member::getTeam, Member::getName, (a, b) -> a, TreeMap::new));
        System.out.println(firstByTeam);
    }
}
