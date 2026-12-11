package com.example.javamid.ch03;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * 중급 3편 "결과 모으기" 절.
 *  - groupingBy: 첫 번째 인자의 결과(팀)를 키로 원소를 묶고, 묶음마다 세 번째 인자의 Collector 를 적용한다.
 *  - counting 은 원소 수를 세고, mapping 은 회원에서 이름을 꺼내고, joining 은 이름을 쉼표로 잇는다.
 *  - partitioningBy: 조건의 결과인 true 와 false 두 키로만 나눈다.
 * TreeMap::new 는 출력 순서를 키 순서로 맞추려고 넘긴 것이다.
 */
public class Grouping {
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
        Map<String, Long> countByTeam = members.stream()
            .collect(Collectors.groupingBy(Member::getTeam, TreeMap::new, Collectors.counting()));
        System.out.println(countByTeam);
        Map<String, String> namesByTeam = members.stream()
            .collect(Collectors.groupingBy(Member::getTeam, TreeMap::new,
                Collectors.mapping(Member::getName, Collectors.joining(", "))));
        System.out.println(namesByTeam);
        Map<Boolean, List<String>> over30 = members.stream()
            .collect(Collectors.partitioningBy(m -> m.getAge() >= 30,
                Collectors.mapping(Member::getName, Collectors.toList())));
        System.out.println(over30);
    }
}
