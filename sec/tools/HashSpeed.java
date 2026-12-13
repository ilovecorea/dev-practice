import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

// 5편: 비밀번호 후보 하나를 확인하는 데 드는 시간을 두 방식으로 비교한다.
public class HashSpeed {
    public static void main(String[] args) throws Exception {
        byte[] salt = new byte[16];
        String password = "kim1234!";

        // 1) 솔트를 붙인 SHA-256 한 번
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        int n1 = 1_000_000;
        long t1 = System.nanoTime();
        for (int i = 0; i < n1; i++) {
            md.update(salt);
            md.digest(password.getBytes(StandardCharsets.UTF_8));
        }
        double perSec1 = n1 / ((System.nanoTime() - t1) / 1e9);

        // 2) PBKDF2-HMAC-SHA-256, 반복 600,000번
        SecretKeyFactory f = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        int n2 = 20;
        long t2 = System.nanoTime();
        for (int i = 0; i < n2; i++) {
            f.generateSecret(new PBEKeySpec(password.toCharArray(), salt, 600_000, 256)).getEncoded();
        }
        double perSec2 = n2 / ((System.nanoTime() - t2) / 1e9);

        System.out.printf("SHA-256 + 솔트        : 초당 %,.0f개%n", perSec1);
        System.out.printf("PBKDF2 600,000회 반복 : 초당 %,.1f개%n", perSec2);
        System.out.printf("차이                  : %,.0f배%n", perSec1 / perSec2);
    }
}
