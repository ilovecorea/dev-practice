import java.security.Security;
import java.util.Arrays;
import javax.net.ssl.SSLContext;

// 업데이트 번호 대신 기능이 실제로 있는지 직접 확인한다.
public class FeatureCheck {
    public static void main(String[] args) throws Exception {
        // JFR: jdk.jfr.Recording 클래스가 있으면 JFR API를 쓸 수 있다.
        boolean jfr;
        try {
            Class.forName("jdk.jfr.Recording");
            jfr = true;
        } catch (ClassNotFoundException e) {
            jfr = false;
        }
        System.out.println("JFR API = " + jfr);

        // TLS: 이 JDK가 지원하는 프로토콜과 기본으로 켜 둔 프로토콜
        SSLContext context = SSLContext.getDefault();
        System.out.println("지원 프로토콜 = "
                + Arrays.toString(
                        context.getSupportedSSLParameters().getProtocols()));
        System.out.println("기본 프로토콜 = "
                + Arrays.toString(
                        context.getDefaultSSLParameters().getProtocols()));

        // java.security 파일의 설정: 금지한 TLS 알고리즘
        System.out.println("jdk.tls.disabledAlgorithms = "
                + Security.getProperty("jdk.tls.disabledAlgorithms"));
    }
}
