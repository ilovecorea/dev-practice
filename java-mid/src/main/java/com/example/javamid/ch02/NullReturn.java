package com.example.javamid.ch02;

import java.util.HashMap;
import java.util.Map;

/**
 * 중급 2편 "null 반환과 Optional" 절. 글의 NullRet 예제다.
 * findNickname 은 별명이 없으면 Map.get 의 결과인 null 을 그대로 반환한다.
 * 호출하는 쪽이 null 검사 없이 toUpperCase 를 호출하면 NullPointerException 이 발생한다.
 *
 * 글에서는 예외가 main 밖으로 나가 "Exception in thread ..." 가 출력된다.
 * 여기서는 테스트가 출력을 비교할 수 있게 예외를 잡아 메시지만 출력한다.
 * 메시지 안의 클래스 이름은 이 프로젝트의 이름(NullReturn)으로 나온다. 글과 같은 메시지와 Java 8, 11의 결과는
 * versions/ch02/NullRet 에서 확인한다.
 */
public class NullReturn {
    static Map<String, String> nicknames = new HashMap<>();

    /** 회원 아이디로 별명을 찾는다. 별명이 없으면 null 을 반환한다. 반환 타입만 봐서는 그 사실을 알 수 없다. */
    static String findNickname(String id) {
        return nicknames.get(id);
    }

    public static void main(String[] args) {
        nicknames.put("kim", "kimchi");
        System.out.println(findNickname("kim").toUpperCase());
        try {
            System.out.println(findNickname("lee").toUpperCase());
        } catch (NullPointerException e) {
            // Java 17 이상은 무엇이 null 이었는지 메시지로 알려 준다. Java 8과 11은 메시지가 null 이다.
            System.out.println("NullPointerException: " + e.getMessage());
        }
    }
}
