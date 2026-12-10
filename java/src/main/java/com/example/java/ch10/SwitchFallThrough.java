package com.example.java.ch10;

/**
 * 10편 「break 누락과 fall-through」
 * case "MON" 에 break 가 빠져 있다. 컴파일 오류는 없지만, default 의 문장까지 실행되어 틀린 결과가 나온다.
 * 일부러 둔 오류이므로 고치지 않는다.
 */
public class SwitchFallThrough {

    static String kind(String day) {
        String r;
        switch (day) {
            case "SAT":
            case "SUN":
                r = "weekend";
                break;
            case "MON":
                r = "start";
                // break 가 없어서 아래 default 로 넘어간다(fall-through).
            default:
                r = "weekday";
        }
        return r;
    }

    public static void main(String[] args) {
        System.out.println(kind("SAT") + " " + kind("MON") + " " + kind("TUE"));
    }
}
