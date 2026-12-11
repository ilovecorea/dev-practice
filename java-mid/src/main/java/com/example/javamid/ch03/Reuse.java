package com.example.javamid.ch03;

import java.util.stream.Stream;

/**
 * 중급 3편 "스트림의 재사용 금지" 절.
 * 스트림은 최종 연산을 한 번 실행하면 다시 쓸 수 없다. 두 번째 count 에서 IllegalStateException 이 발생한다.
 * 글에서는 예외가 main 밖으로 나간다. 여기서는 예외를 잡아 종류와 메시지를 출력한다.
 */
public class Reuse {
    public static void main(String[] args) {
        Stream<String> s = Stream.of("a", "b");
        System.out.println(s.count());
        try {
            System.out.println(s.count());
        } catch (IllegalStateException e) {
            System.out.println(e);
        }
    }
}
