package com.example.deposit.account;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/** 실명번호를 암호화하고, 중복 확인에 쓸 HMAC 값을 만든다. */
public class RealNameCrypto {

    private static final int IV_LENGTH = 12;
    private static final int TAG_BITS = 128;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final SecretKeySpec encKey;
    private final SecretKeySpec macKey;

    public RealNameCrypto(String encKeyBase64, String macKeyBase64) {
        this.encKey = new SecretKeySpec(decodeKey(encKeyBase64, "RN_ENC_KEY"), "AES");
        this.macKey = new SecretKeySpec(decodeKey(macKeyBase64, "RN_MAC_KEY"), "HmacSHA256");
    }

    public static RealNameCrypto fromEnv() {
        return new RealNameCrypto(System.getenv("RN_ENC_KEY"), System.getenv("RN_MAC_KEY"));
    }

    /** AES-256-GCM으로 암호화한다. 결과는 IV(12바이트) 뒤에 암호문과 인증 태그를 붙인 값이다. */
    public byte[] encrypt(String realNameNo) {
        try {
            byte[] iv = new byte[IV_LENGTH];
            RANDOM.nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, encKey, new GCMParameterSpec(TAG_BITS, iv));
            byte[] encrypted = cipher.doFinal(realNameNo.getBytes(StandardCharsets.US_ASCII));
            return ByteBuffer.allocate(iv.length + encrypted.length).put(iv).put(encrypted).array();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("실명번호 암호화 실패", e);
        }
    }

    public String decrypt(byte[] stored) {
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, encKey, new GCMParameterSpec(TAG_BITS, stored, 0, IV_LENGTH));
            byte[] plain = cipher.doFinal(stored, IV_LENGTH, stored.length - IV_LENGTH);
            return new String(plain, StandardCharsets.US_ASCII);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("실명번호 복호화 실패", e);
        }
    }

    /** 같은 실명번호면 늘 같은 값이 나오므로, 암호문 대신 이 값으로 고객을 찾는다. */
    public byte[] mac(String realNameNo) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(macKey);
            return mac.doFinal(realNameNo.getBytes(StandardCharsets.US_ASCII));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("실명번호 HMAC 계산 실패", e);
        }
    }

    private static byte[] decodeKey(String base64, String name) {
        if (base64 == null || base64.isBlank()) {
            throw new IllegalStateException(name + " 환경 변수가 없습니다");
        }
        byte[] key = Base64.getDecoder().decode(base64);
        if (key.length != 32) {
            throw new IllegalStateException(name + " 는 32바이트여야 합니다: " + key.length);
        }
        return key;
    }
}
