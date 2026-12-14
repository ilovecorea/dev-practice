import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * HTTPS 주소에 접속해 응답 코드를 출력하고, 실패하면 예외 메시지를 원인까지 출력합니다.
 * 신뢰 저장소와 키 저장소는 JVM 옵션으로 지정합니다.
 *   java -Djavax.net.ssl.trustStore=truststore.p12 -Djavax.net.ssl.trustStorePassword=changeit TlsCheck.java https://app.lab.test:4433/
 * 상호 TLS 서버에 접속할 때는 javax.net.ssl.keyStore 와 javax.net.ssl.keyStorePassword 를 함께 지정합니다.
 */
public class TlsCheck {
    public static void main(String[] args) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder(URI.create(args[0])).build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("HTTP " + response.statusCode());
        } catch (Exception e) {
            // 가장 바깥 예외부터 원인 예외까지 차례로 출력한다
            for (Throwable t = e; t != null; t = t.getCause()) {
                System.out.println(t.getClass().getName() + ": " + t.getMessage());
            }
        }
    }
}
