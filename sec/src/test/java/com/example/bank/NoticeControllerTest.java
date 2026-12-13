package com.example.bank;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

// 9편 조치 확인: 고객 이름에 ${...}를 넣어도 변수로 해석하지 않고 글자 그대로 돌려준다.
class NoticeControllerTest {

    @Test
    void lookupInNameIsNotEvaluated() {
        String out = new NoticeController().notice("${env:BANK_CRYPTO_KEK}");
        assertTrue(out.startsWith("${env:BANK_CRYPTO_KEK} 고객님, "));
    }
}
