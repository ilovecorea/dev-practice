package com.example.java.ch10;

/**
 * 10편 「enum의 switch 표현식」
 * Level 의 상수 세 개를 모두 처리하므로 default 가 없어도 컴파일된다.
 * 상수를 하나 빠뜨렸을 때의 오류는 errors/ch10/EnumMiss.java 에서 확인한다.
 */
public class EnumSwitch {

    enum Level { LOW, MID, HIGH }

    static int weight(Level l) {
        return switch (l) {
            case LOW -> 1;
            case MID -> 5;
            case HIGH -> 10;
        };
    }

    public static void main(String[] args) {
        System.out.println(weight(Level.LOW) + " " + weight(Level.MID) + " " + weight(Level.HIGH));
    }
}
