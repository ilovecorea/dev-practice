package com.example.discount.internal;

/**
 * 등급별 할인율(%)을 정한다. 공개하지 않은 패키지에 있어 모듈 밖에서는 쓸 수 없다.
 * 글에는 이 클래스의 코드가 없다. 실행 결과(VIP 10000원 -> 9000원)에 맞춰 VIP 를 10%로 정했다.
 */
public class Rate {
    public static int of(String grade) {
        switch (grade) {
            case "VIP": return 10;
            case "GOLD": return 5;
            default: return 0;
        }
    }
}
