import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public class HashCheck {
    public static void main(String[] args) throws Exception {
        byte[] data = Files.readAllBytes(Path.of(args[0]));

        // SHA-256 해시값
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(data);
        System.out.println("SHA-256     " + HexFormat.of().formatHex(digest));

        // HMAC-SHA256 값. 키는 openssl -hmac 과 같은 문자열을 바이트로 바꿔 쓴다.
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(args[1].getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        System.out.println("HMAC-SHA256 " + HexFormat.of().formatHex(mac.doFinal(data)));
    }
}
