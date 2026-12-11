package com.example.javamid.ch01;

import java.util.Arrays;
import java.util.List;

/**
 * 중급 1편 "변수 캡처" 절.
 * 람다식은 바깥 지역 변수의 값을 복사해 쓰므로, 그 변수는 final 이거나 값을 한 번만 대입한 변수여야 한다.
 * 개수를 세야 하면 값을 담을 객체(여기서는 원소가 하나인 배열)를 캡처하고 그 안의 값을 바꾼다.
 * 이 방법은 한 스레드에서만 안전하다.
 * 지역 변수를 직접 바꿨을 때의 컴파일 오류는 errors/ch01/CaptureCount.java 에 있다.
 */
public class Capture {
    public static void main(String[] args) {
        int[] count = { 0 };
        List<String> names = Arrays.asList("Kim", "Lee");
        names.forEach(n -> count[0]++);    // count 에 다른 배열을 대입하지 않으므로 count 는 effectively final 이다.
        System.out.println(count[0]);
        String suffix = "!";
        names.forEach(n -> System.out.println(n + suffix));   // 값을 바꾸지 않는 지역 변수는 그대로 캡처할 수 있다.
    }
}
