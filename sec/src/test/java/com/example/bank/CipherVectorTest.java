package com.example.bank;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.security.Security;
import java.util.HexFormat;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

// 5편: 라이브러리의 ARIA와 SEED가 표준 문서의 테스트 벡터와 같은 결과를 내는지 확인한다.
class CipherVectorTest {
    private static final HexFormat HEX = HexFormat.of();

    @BeforeAll
    static void addProvider() {
        Security.addProvider(new BouncyCastleProvider());
    }

    private static String encryptBlock(String algorithm, String keyHex, String plainHex) throws Exception {
        Cipher cipher = Cipher.getInstance(algorithm + "/ECB/NoPadding", "BC"); // 블록 하나만 확인한다.
        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(HEX.parseHex(keyHex), algorithm));
        return HEX.formatHex(cipher.doFinal(HEX.parseHex(plainHex)));
    }

    @Test
    void aria256() throws Exception { // RFC 5794 부록 A.3
        assertEquals("f92bd7c79fb72e2f2b8f80c1972d24fc", encryptBlock("ARIA",
                "000102030405060708090a0b0c0d0e0f101112131415161718191a1b1c1d1e1f",
                "00112233445566778899aabbccddeeff"));
    }

    @Test
    void seed128() throws Exception { // RFC 4269 부록 B.1
        assertEquals("5ebac6e0054e166819aff1cc6d346cdb", encryptBlock("SEED",
                "00000000000000000000000000000000",
                "000102030405060708090a0b0c0d0e0f"));
    }
}
