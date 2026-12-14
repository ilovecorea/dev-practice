import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.PSSParameterSpec;
import java.security.spec.X509EncodedKeySpec;

public class SignCheck {
    public static void main(String[] args) throws Exception {
        // openssl pkey -pubin -outform DER 로 만든 공개 키
        PublicKey key = KeyFactory.getInstance("RSA")
                .generatePublic(new X509EncodedKeySpec(Files.readAllBytes(Path.of(args[0]))));
        byte[] data = Files.readAllBytes(Path.of(args[1]));

        // openssl dgst -sha256 -sign 의 기본 방식(PKCS#1 v1.5)
        Signature pkcs1 = Signature.getInstance("SHA256withRSA");
        pkcs1.initVerify(key);
        pkcs1.update(data);
        System.out.println("PKCS#1 v1.5  " + pkcs1.verify(Files.readAllBytes(Path.of(args[2]))));

        // openssl dgst -sha256 -sigopt rsa_padding_mode:pss -sigopt rsa_pss_saltlen:32
        Signature pss = Signature.getInstance("RSASSA-PSS");
        pss.setParameter(new PSSParameterSpec("SHA-256", "MGF1", MGF1ParameterSpec.SHA256, 32, 1));
        pss.initVerify(key);
        pss.update(data);
        System.out.println("PSS          " + pss.verify(Files.readAllBytes(Path.of(args[3]))));
    }
}
