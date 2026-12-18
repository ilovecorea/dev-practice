package com.example.inner.info;

/** 정보계로 넘기는 값의 가림 처리(9편). 가림 방법 자체는 금융 서비스 보안 실습에서 다룬다. */
final class Masking {
    private Masking() {
    }

    /** 이름의 첫 글자와 마지막 글자만 남긴다. 두 글자 이름은 첫 글자만 남긴다. */
    static String name(String s) {
        if (s == null || s.length() < 2) {
            return s;
        }
        if (s.length() == 2) {
            return s.charAt(0) + "*";
        }
        return s.charAt(0) + "*".repeat(s.length() - 2) + s.charAt(s.length() - 1);
    }
}
