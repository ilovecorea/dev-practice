package com.example.lock.app;

import com.example.lock.RateUtil;

/**
 * 실행할 때 클래스패스에 들어간 rate-util 의 버전을 출력한다.
 * 버전 범위나 1.+ 로 선언한 의존성이 실제로 어느 버전으로 정해졌는지 이 출력으로 확인한다.
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("rate-util " + RateUtil.version());
    }
}
