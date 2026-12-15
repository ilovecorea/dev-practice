package com.example.repro;

/**
 * 재현 가능한 빌드 실습에 쓰는 가장 작은 앱.
 * 소스가 바뀌지 않아도 JAR 의 체크섬이 달라지는 요인(파일 시각, 권한, 플러그인 버전, JDK)을
 * 확인하려는 것이므로, 클래스는 이것 하나만 둔다.
 */
public class App {
    public static void main(String[] args) {
        System.out.println("hello");
    }
}
