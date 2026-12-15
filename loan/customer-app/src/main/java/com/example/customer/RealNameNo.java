package com.example.customer;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** 실명번호를 암호화하고, 중복 확인용 해시와 화면용 마스킹 값을 만든다. 키는 환경 변수로 받는다. */
@Component
public class RealNameNo {

    private final SecretKeySpec encKey;
    private final SecretKeySpec hashKey;
    private final SecureRandom random = new SecureRandom();

    public RealNameNo(@Value("${real-name.enc-key}") String encKey, @Value("${real-name.hash-key}") String hashKey) {
        this.encKey = new SecretKeySpec(Base64.getDecoder().decode(encKey), "AES");
        this.hashKey = new SecretKeySpec(Base64.getDecoder().decode(hashKey), "HmacSHA256");
    }

    /** AES-GCM 암호문. 앞 12바이트는 IV다. */
    public byte[] encrypt(String rn) {
        try {
            byte[] iv = new byte[12];
            random.nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, encKey, new GCMParameterSpec(128, iv));
            byte[] body = cipher.doFinal(digits(rn).getBytes(StandardCharsets.UTF_8));
            byte[] out = new byte[iv.length + body.length];
            System.arraycopy(iv, 0, out, 0, iv.length);
            System.arraycopy(body, 0, out, iv.length, body.length);
            return out;
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    /** 같은 실명번호에서는 늘 같은 값이 나오는 HMAC-SHA256 해시. */
    public String hash(String rn) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(hashKey);
            return HexFormat.of().formatHex(mac.doFinal(digits(rn).getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    /** 앞 7자리만 보이고 나머지는 가린다(실습에서 정한 형식). */
    public String mask(String rn) {
        String d = digits(rn);
        return d.substring(0, 6) + "-" + d.charAt(6) + "******";
    }

    private static String digits(String rn) {
        return rn.replace("-", "");
    }
}
