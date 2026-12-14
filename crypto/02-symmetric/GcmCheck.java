import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HexFormat;
import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class GcmCheck {
    public static void main(String[] args) throws Exception {
        HexFormat hex = HexFormat.of();
        byte[] plain = Files.readAllBytes(Path.of(args[0]));
        SecretKeySpec key = new SecretKeySpec(hex.parseHex(args[1]), "AES"); // 32바이트 키
        byte[] iv = hex.parseHex(args[2]);                                    // 12바이트 IV

        // 암호화. 출력 끝 16바이트가 인증 태그다.
        Cipher enc = Cipher.getInstance("AES/GCM/NoPadding");
        enc.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, iv));
        byte[] sealed = enc.doFinal(plain);
        System.out.println("plain  " + plain.length + " bytes");
        System.out.println("sealed " + sealed.length + " bytes " + hex.formatHex(sealed));

        // 그대로 복호화
        System.out.println("decrypt  " + new String(decrypt(key, iv, sealed)));

        // 암호문 첫 바이트를 바꾼 뒤 복호화
        sealed[0] ^= 0x08;
        try {
            decrypt(key, iv, sealed);
        } catch (AEADBadTagException e) {
            System.out.println("tampered " + e);
        }
    }

    static byte[] decrypt(SecretKeySpec key, byte[] iv, byte[] sealed) throws Exception {
        Cipher dec = Cipher.getInstance("AES/GCM/NoPadding");
        dec.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, iv));
        return dec.doFinal(sealed);
    }
}
