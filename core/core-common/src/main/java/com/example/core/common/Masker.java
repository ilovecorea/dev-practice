package com.example.core.common;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/** 로그와 거래 로그에 남기는 개인정보를 가린다. */
public final class Masker {

    /** 값 전체를 이름이나 계좌번호로 보고 가릴 요청 항목. */
    private static final Set<String> ACCOUNT_KEYS = Set.of("accountNo", "fromAccountNo", "toAccountNo");
    private static final Set<String> NAME_KEYS = Set.of("holderName");

    /** 문장 안의 계좌번호: 지점-상품-일련번호(-검증 숫자). 일련번호의 앞 4자리를 가린다. */
    private static final Pattern ACCOUNT_IN_TEXT = Pattern.compile("(\\d{3}-\\d{2}-)\\d{4}(\\d{2}(?:-\\d)?)");

    private Masker() {
    }

    /** 요청 본문의 계좌번호와 이름 항목을 가린 사본을 만든다. 원본은 바꾸지 않는다. */
    public static Map<String, Object> mask(Map<String, Object> body) {
        Map<String, Object> copy = new LinkedHashMap<>();
        body.forEach((k, v) -> {
            if (v instanceof String s && ACCOUNT_KEYS.contains(k)) {
                copy.put(k, maskText(s));
            } else if (v instanceof String s && NAME_KEYS.contains(k)) {
                copy.put(k, maskName(s));
            } else {
                copy.put(k, v);
            }
        });
        return copy;
    }

    /** 문장 안의 계좌번호를 모두 가린다. 100-01-000001 은 100-01-****01 이 된다. */
    public static String maskText(String text) {
        return text == null ? null : ACCOUNT_IN_TEXT.matcher(text).replaceAll("$1****$2");
    }

    /** 이름은 첫 글자와 마지막 글자만 남긴다. 두 글자 이름은 첫 글자만 남긴다. */
    public static String maskName(String name) {
        if (name == null || name.length() < 2) {
            return name;
        }
        if (name.length() == 2) {
            return name.charAt(0) + "*";
        }
        return name.charAt(0) + "*".repeat(name.length() - 2) + name.charAt(name.length() - 1);
    }
}
