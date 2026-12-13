package com.example.bank;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.Key;
import java.security.SecureRandom;
import java.security.Security;
import java.util.Base64;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;
import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

// 5편 조치: 계좌번호를 ARIA-256-GCM으로 암호화하고, 검색용 값은 HMAC-SHA-256으로 따로 만든다.
// 6편 조치: 키는 키 암호화 키(KEK)로 암호화한 값만 별도 설정 파일에서 읽고, 암호문 앞에 키 버전을 붙인다.
@Component
public final class AccountCrypto {
    private static final String TRANSFORMATION = "ARIA/GCM/NoPadding";
    private static final int IV_BYTES = 12;   // GCM 초기화 벡터 96비트
    private static final int TAG_BITS = 128;  // 인증 태그 128비트
    private static final String LEGACY_VERSION = "v1"; // 5편에서 버전 없이 저장한 암호문
    private final Map<String, SecretKey> dataKeys = new HashMap<>();
    private final String currentVersion;
    private final SecretKey indexKey;
    private final SecureRandom random = new SecureRandom();

    static {
        Security.addProvider(new BouncyCastleProvider()); // JDK에 없는 ARIA를 쓰려고 등록한다.
    }

    public AccountCrypto(Environment env) {
        Binder binder = Binder.get(env);
        // KEK는 별도 설정 파일이 아니라 환경 변수 BANK_CRYPTO_KEK로 받는다.
        SecretKey kek = new SecretKeySpec(Base64.getDecoder().decode(env.getRequiredProperty("bank.crypto.kek")), "ARIA");
        Map<String, String> wrapped = binder.bind("bank.crypto.data-keys", Bindable.mapOf(String.class, String.class))
                .orElseThrow(() -> new IllegalStateException("bank.crypto.data-keys 설정이 없습니다."));
        wrapped.forEach((version, value) -> dataKeys.put(version, unwrap(kek, value, "ARIA")));
        this.currentVersion = env.getRequiredProperty("bank.crypto.current");
        if (!dataKeys.containsKey(currentVersion)) {
            throw new IllegalStateException("현재 키 버전 " + currentVersion + "의 키가 없습니다.");
        }
        this.indexKey = unwrap(kek, env.getRequiredProperty("bank.crypto.index-key"), "HmacSHA256");
    }

    // KEK로 암호화해 둔 키를 복호화해 메모리에만 둔다. KEK가 틀리면 무결성 확인이 실패해 앱이 시작되지 않는다.
    private static SecretKey unwrap(SecretKey kek, String wrapped, String algorithm) {
        try {
            Cipher cipher = Cipher.getInstance("ARIAWrap", BouncyCastleProvider.PROVIDER_NAME);
            cipher.init(Cipher.UNWRAP_MODE, kek);
            Key key = cipher.unwrap(Base64.getDecoder().decode(wrapped), algorithm, Cipher.SECRET_KEY);
            return (SecretKey) key;
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("키를 복호화하지 못했습니다. KEK가 맞는지 확인하세요.", e);
        }
    }

    public String currentVersion() {
        return currentVersion;
    }

    // 저장 값: 키 버전 + ":" + Base64(초기화 벡터 12바이트 + 암호문과 인증 태그)
    public String encrypt(String acctNo) {
        try {
            byte[] iv = new byte[IV_BYTES];
            random.nextBytes(iv); // 암호화할 때마다 새 초기화 벡터를 쓴다.
            Cipher cipher = Cipher.getInstance(TRANSFORMATION, BouncyCastleProvider.PROVIDER_NAME);
            cipher.init(Cipher.ENCRYPT_MODE, dataKeys.get(currentVersion), new GCMParameterSpec(TAG_BITS, iv));
            byte[] ct = cipher.doFinal(acctNo.getBytes(StandardCharsets.UTF_8));
            return currentVersion + ":" + Base64.getEncoder().encodeToString(
                    ByteBuffer.allocate(iv.length + ct.length).put(iv).put(ct).array());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("계좌번호 암호화 실패", e);
        }
    }

    // 암호문 앞의 버전으로 복호화할 키를 고른다.
    public static String versionOf(String stored) {
        int i = stored.indexOf(':');
        return i < 0 ? LEGACY_VERSION : stored.substring(0, i);
    }

    public String decrypt(String stored) {
        String version = versionOf(stored);
        SecretKey key = dataKeys.get(version);
        if (key == null) {
            throw new IllegalStateException("키 버전 " + version + "의 키가 없습니다.");
        }
        try {
            byte[] all = Base64.getDecoder().decode(stored.substring(stored.indexOf(':') + 1));
            Cipher cipher = Cipher.getInstance(TRANSFORMATION, BouncyCastleProvider.PROVIDER_NAME);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, all, 0, IV_BYTES));
            byte[] pt = cipher.doFinal(all, IV_BYTES, all.length - IV_BYTES); // 암호문이 위변조되었으면 예외가 발생한다.
            return new String(pt, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("계좌번호 복호화 실패", e);
        }
    }

    // 같은 계좌번호는 항상 같은 값이 되므로, 이 값으로 계좌를 찾는다.
    public String index(String acctNo) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(indexKey);
            return HexFormat.of().formatHex(mac.doFinal(acctNo.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("계좌번호 검색용 값 생성 실패", e);
        }
    }
}
