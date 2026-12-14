import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

public class EccSignCheck {
    // 사용: java EccSignCheck.java <파일> <Ed25519 공개 키 DER> <Ed25519 서명> <EC 공개 키 DER> <ECDSA 서명> <EC 개인 키 DER>
    public static void main(String[] args) throws Exception {
        byte[] data = Files.readAllBytes(Path.of(args[0]));

        // openssl pkeyutl -sign -rawin 으로 만든 Ed25519 서명
        PublicKey ed = KeyFactory.getInstance("Ed25519")
                .generatePublic(new X509EncodedKeySpec(Files.readAllBytes(Path.of(args[1]))));
        Signature edVerify = Signature.getInstance("Ed25519");
        edVerify.initVerify(ed);
        edVerify.update(data);
        System.out.println("Ed25519        " + edVerify.verify(Files.readAllBytes(Path.of(args[2]))));

        // openssl dgst -sha256 -sign 으로 만든 ECDSA 서명(DER 형식)
        PublicKey ec = KeyFactory.getInstance("EC")
                .generatePublic(new X509EncodedKeySpec(Files.readAllBytes(Path.of(args[3]))));
        Signature ecVerify = Signature.getInstance("SHA256withECDSA");
        ecVerify.initVerify(ec);
        ecVerify.update(data);
        System.out.println("ECDSA(DER)     " + ecVerify.verify(Files.readAllBytes(Path.of(args[4]))));

        // r 과 s 를 이어 붙인 형식(P1363). JWT의 ES256 서명이 이 형식이다
        PrivateKey ecPriv = KeyFactory.getInstance("EC")
                .generatePrivate(new PKCS8EncodedKeySpec(Files.readAllBytes(Path.of(args[5]))));
        Signature p1363 = Signature.getInstance("SHA256withECDSAinP1363Format");
        p1363.initSign(ecPriv);
        p1363.update(data);
        System.out.println("ECDSA(P1363)   " + p1363.sign().length + " bytes");
    }
}
