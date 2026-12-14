import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import javax.crypto.Cipher;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;

public class RsaOaepCheck {
    public static void main(String[] args) throws Exception {
        // openssl pkey -outform DER 로 만든 PKCS#8 개인 키
        PrivateKey key = KeyFactory.getInstance("RSA")
                .generatePrivate(new PKCS8EncodedKeySpec(Files.readAllBytes(Path.of(args[0]))));
        byte[] data = Files.readAllBytes(Path.of(args[1]));

        // 1) 이름만 지정: OAEP 해시는 SHA-256, MGF1 해시는 SHA-1
        try {
            Cipher c = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
            c.init(Cipher.DECRYPT_MODE, key);
            System.out.println("name only  " + new String(c.doFinal(data)));
        } catch (Exception e) {
            System.out.println("name only  " + e);
        }

        // 2) MGF1 해시까지 SHA-256으로 지정: openssl -pkeyopt rsa_oaep_md:sha256 과 같다
        OAEPParameterSpec spec = new OAEPParameterSpec("SHA-256", "MGF1",
                MGF1ParameterSpec.SHA256, PSource.PSpecified.DEFAULT);
        Cipher c = Cipher.getInstance("RSA/ECB/OAEPPadding");
        c.init(Cipher.DECRYPT_MODE, key, spec);
        System.out.println("with spec  " + new String(c.doFinal(data)));
    }
}
