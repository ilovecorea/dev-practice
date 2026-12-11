package com.example.rule;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * 실명번호를 암호화하고, 중복 확인용 해시와 화면 표시용 마스킹 값을 만든다.
 *
 * <p>금융 업무 규정 실습 2편 "Java로 실명확인 기록과 함께 계좌 개설하기" 절에서 만들고, 3편의 {@code CddDemo} 에서도 쓴다.
 *
 * <p>실명번호 하나를 세 가지 값으로 나눠 저장한다. 암호문(rn_enc)은 원래 값을 되찾을 때, 해시(rn_hash)는 같은 실명번호의 고객을 찾을 때, 마스킹 값(rn_masked)은 화면에 보여 줄 때 쓴다.
 *
 * <p>혼자 실행하지 않는다. 키 두 개는 {@code RN_ENC_KEY}, {@code RN_HASH_KEY} 환경 변수에서 읽어 생성자에 넘긴다.
 */
public final class RealNameNo {

    private static final SecureRandom RANDOM = new SecureRandom();
    private final SecretKeySpec encKey;
    private final SecretKeySpec hashKey;

    // 두 키는 Base64로 적은 값이다. 암호화 키와 해시 키를 따로 쓴다
    public RealNameNo(String encKeyBase64, String hashKeyBase64) {
        this.encKey = new SecretKeySpec(Base64.getDecoder().decode(encKeyBase64), "AES");
        this.hashKey = new SecretKeySpec(Base64.getDecoder().decode(hashKeyBase64), "HmacSHA256");
    }

    /** AES-GCM으로 암호화한다. 결과는 IV(12바이트) 뒤에 암호문을 이어 붙인 값이다. */
    public byte[] encrypt(String rn) throws GeneralSecurityException {
        // IV를 매번 새로 만들므로 같은 실명번호도 암호문은 매번 달라진다
        byte[] iv = new byte[12];
        RANDOM.nextBytes(iv);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, encKey, new GCMParameterSpec(128, iv));
        byte[] body = cipher.doFinal(normalize(rn).getBytes(StandardCharsets.UTF_8));
        return ByteBuffer.allocate(iv.length + body.length).put(iv).put(body).array();
    }

    /** 저장한 값의 앞 12바이트를 IV로 읽고, 나머지를 복호화한다. */
    public String decrypt(byte[] stored) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, encKey, new GCMParameterSpec(128, stored, 0, 12));
        return new String(cipher.doFinal(stored, 12, stored.length - 12), StandardCharsets.UTF_8);
    }

    /** 같은 실명번호에서는 늘 같은 값이 나오므로, 암호문을 풀지 않고 중복을 찾을 수 있다. */
    public byte[] hash(String rn) throws GeneralSecurityException {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(hashKey);
        return mac.doFinal(normalize(rn).getBytes(StandardCharsets.UTF_8));
    }

    /** 앞 7자리만 남기고 나머지는 *로 가린다. 예: 001301-3****** */
    public static String mask(String rn) {
        String n = normalize(rn);
        String shown = n.substring(0, Math.min(7, n.length()));
        String masked = shown + "*".repeat(n.length() - shown.length());
        // 13자리(주민등록번호 형식)이면 앞 6자리 뒤에 하이픈을 넣는다
        return masked.length() == 13 ? masked.substring(0, 6) + "-" + masked.substring(6) : masked;
    }

    // 하이픈과 앞뒤 공백을 뺀다. 적는 방식이 달라도 같은 실명번호는 같은 해시가 나오게 한다
    private static String normalize(String rn) {
        return rn.replace("-", "").trim();
    }
}
