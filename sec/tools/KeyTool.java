import java.security.SecureRandom;
import java.security.Security;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

// 6편: 256비트 키를 만들거나 기존 키를 받아, 환경 변수 BANK_CRYPTO_KEK의 KEK로 암호화(키 랩)해 출력한다.
//   새 키:     java -cp <bcprov jar> tools/KeyTool.java new
//   기존 키:   java -cp <bcprov jar> tools/KeyTool.java wrap <Base64 키>
// 평문 키는 화면에 출력하지 않는다.
public class KeyTool {
    public static void main(String[] args) throws Exception {
        Security.addProvider(new BouncyCastleProvider());
        String kek = System.getenv("BANK_CRYPTO_KEK");
        if (kek == null || args.length == 0) {
            System.err.println("BANK_CRYPTO_KEK 환경 변수와 new 또는 wrap <Base64 키> 인자가 필요합니다.");
            System.exit(1);
        }
        byte[] key = new byte[32];
        if (args[0].equals("new")) {
            new SecureRandom().nextBytes(key);
        } else {
            key = Base64.getDecoder().decode(args[1]);
        }
        Cipher cipher = Cipher.getInstance("ARIAWrap", "BC"); // RFC 3394 키 랩을 ARIA 블록 암호로 수행한다.
        cipher.init(Cipher.WRAP_MODE, new SecretKeySpec(Base64.getDecoder().decode(kek), "ARIA"));
        System.out.println(Base64.getEncoder().encodeToString(cipher.wrap(new SecretKeySpec(key, "ARIA"))));
    }
}
