package com.example.javamid.ch09;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * 중급 9편 "HttpURLConnection과 HttpClient의 차이" 절.
 * Java 8 방식으로 계좌 정보를 조회한다. 연결 객체에 요청 방식과 시간 제한을 설정하고 입력 스트림에서 본문을 읽는다.
 * new URL(String) 생성자는 Java 20부터 deprecated API다(LTS 기준 Java 21). 그래서 이 프로젝트를 빌드하면
 * "uses or overrides a deprecated API" 안내가 나온다. 경고 문구는 errors/ch09/LegacyUrl.java 로 확인한다.
 * HttpURLConnection 을 계속 써야 하면 URI.create("…").toURL() 로 URL 객체를 만든다.
 */
public class Legacy {
    public static void main(String[] args) throws Exception {
        try (MockServer server = MockServer.start(0)) {
            URL url = new URL(server.url("/accounts/1001"));
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(2000);
            conn.setReadTimeout(2000);
            int status = conn.getResponseCode();
            try (InputStream in = conn.getInputStream()) {
                // 응답 본문을 입력 스트림에서 직접 읽어 바이트 배열에 모은다.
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
}
