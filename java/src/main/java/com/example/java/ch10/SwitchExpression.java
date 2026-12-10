package com.example.java.ch10;

/**
 * 10편 「화살표 case와 switch 표현식」
 * 화살표 case 는 화살표 오른쪽만 실행하고 다음 case 로 넘어가지 않는다.
 * 문장이 여러 개 필요하면 블록을 만들고 yield 로 값을 돌려준다.
 */
public class SwitchExpression {

    static String kind(String day) {
        return switch (day) {
            case "SAT", "SUN" -> "weekend";
            case "MON" -> "start";
            default -> "weekday";
        };
    }

    static int score(String day) {
        return switch (day) {
            case "SAT", "SUN" -> 0;
            default -> {
                int n = day.length();
                yield n * 10;
            }
        };
    }

    public static void main(String[] args) {
        System.out.println(kind("SAT") + " " + kind("MON") + " " + kind("TUE"));
        System.out.println(score("SAT") + " " + score("TUE")); // 0 30
    }
}
