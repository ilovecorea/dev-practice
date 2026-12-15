package com.example.fw;

import java.security.MessageDigest;

import sun.misc.BASE64Encoder;

/** 거래 고유키를 만드는 공통 함수 */
public class CryptoUtil {

    public static String txKey(String value) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(value.getBytes("UTF-8"));
            return new BASE64Encoder().encode(hash);
        } catch (Exception e) {
            throw new BizException("E9999", "고유키 생성 오류");
        }
    }
}
