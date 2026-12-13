package com.example.bank;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.GeneralSecurityException;
import java.security.Key;
import java.security.SecureRandom;
import java.security.Security;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

// 8편 소명 근거: ARIAWrap(RFC 3394 키 랩)은 암호화한 키가 바뀌면 복호화를 거부한다.
class KeyWrapIntegrityTest {
    private static final SecureRandom RANDOM = new SecureRandom();

    @BeforeAll
    static void addProvider() {
        Security.addProvider(new BouncyCastleProvider());
    }

    private static byte[] randomBytes(int n) {
        byte[] b = new byte[n];
        RANDOM.nextBytes(b);
        return b;
    }

    private static Key unwrap(SecretKeySpec kek, byte[] wrapped) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("ARIAWrap", "BC");
        cipher.init(Cipher.UNWRAP_MODE, kek);
        return cipher.unwrap(wrapped, "ARIA", Cipher.SECRET_KEY);
    }

    @Test
    void tamperedWrappedKeyIsRejected() throws Exception {
        SecretKeySpec kek = new SecretKeySpec(randomBytes(32), "ARIA");
        SecretKeySpec dataKey = new SecretKeySpec(randomBytes(32), "ARIA");
        Cipher cipher = Cipher.getInstance("ARIAWrap", "BC");
        cipher.init(Cipher.WRAP_MODE, kek);
        byte[] wrapped = cipher.wrap(dataKey);

        // 바꾸지 않은 값은 원래 키로 복호화된다.
        assertArrayEquals(dataKey.getEncoded(), unwrap(kek, wrapped).getEncoded());

        // 한 바이트만 바꿔도 무결성 확인이 실패해 예외가 발생한다.
        wrapped[10] ^= 0x01;
        GeneralSecurityException e = assertThrows(GeneralSecurityException.class, () -> unwrap(kek, wrapped));
        System.out.println("변조한 값 복호화: " + e);
    }
}
