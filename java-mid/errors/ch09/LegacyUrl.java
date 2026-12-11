// 중급 9편 "HttpURLConnection과 HttpClient의 차이" 절. 글에 실린 코드 그대로다. 컴파일만 해서 경고를 확인한다.
// URL(String) 생성자는 LTS 버전 기준으로 Java 21부터 deprecated API다.
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class LegacyUrl {
    public static void main(String[] args) throws Exception {
        URL url = new URL("http://127.0.0.1:8080/accounts/1001");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(2000);
        conn.setReadTimeout(2000);
        int status = conn.getResponseCode();
        try (InputStream in = conn.getInputStream()) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[1024];
            int n;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
            System.out.println(status + " " + new String(out.toByteArray(), StandardCharsets.UTF_8));
        } finally {
            conn.disconnect();
        }
    }
}
