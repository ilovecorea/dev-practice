package com.example.java.ch06;

import java.util.ArrayList;
import java.util.List;

/**
 * 6편 「얕은 불변성과 방어적 복사」
 * record 의 필드는 final 이지만 필드가 가리키는 리스트는 바뀔 수 있다.
 * Bag 은 받은 리스트를 그대로 쓰고, Team 은 List.copyOf 로 바꿀 수 없는 복사본을 만든다.
 */
public class DefensiveCopy {

    record Bag(List<String> items) {}

    record Team(String name, List<String> members) {
        Team {
            members = List.copyOf(members);
        }
    }

    public static void main(String[] args) {
        var list = new ArrayList<>(List.of("Kim"));
        var bag = new Bag(list);
        list.add("Lee");
        System.out.println(bag);   // Bag[items=[Kim, Lee]]

        var team = new Team("A", list);
        list.add("Park");
        System.out.println(team);  // Team[name=A, members=[Kim, Lee]]

        try {
            team.members().add("Choi"); // 복사본은 바꿀 수 없다
        } catch (UnsupportedOperationException e) {
            System.out.println("UnsupportedOperationException");
        }
    }
}
