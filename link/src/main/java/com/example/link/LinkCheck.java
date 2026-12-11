package com.example.link;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * 1편 "실습 환경 만들기"의 연결 확인 프로그램이다.
 * Java 버전과 문자 집합을 출력한 뒤, 모의 대외 기관 서버(MockInstitution)에 접속해
 * HELLO 한 줄을 보내고 응답과 걸린 시간을 출력한다.
 * 4편에서는 길이 헤더를 쓰지 않는 프로그램이 TransferServer 에 붙으면 어떻게 되는지 볼 때 다시 쓴다.
 *
 * 실행: ./gradlew -q installDist 로 빌드한 뒤
 *   java -cp 'build/install/link-practice/lib/*' com.example.link.LinkCheck
 * 환경 변수: MOCK_HOST(기본 localhost), MOCK_PORT(기본 9100), TIMEOUT_MS(기본 3000)
 */
// 모의 대외 기관 서버에 접속해 요청 한 줄을 보내고 응답을 출력한다.
public class LinkCheck {

    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("MOCK_HOST", "localhost");
        int port = Integer.parseInt(System.getenv().getOrDefault("MOCK_PORT", "9100"));
        int timeoutMs = Integer.parseInt(System.getenv().getOrDefault("TIMEOUT_MS", "3000"));

        System.out.println("Java    : " + Runtime.version());
        // 전문은 EUC-KR 로 만들므로, 실행한 Java 가 EUC-KR 을 지원하는지 먼저 확인한다.
        System.out.println("Charset : default " + Charset.defaultCharset()
                + ", EUC-KR supported " + Charset.isSupported("EUC-KR"));

        long start = System.nanoTime();
        try (var socket = new Socket()) {
            // 접속 대기 시간을 정한다. 이 시간 안에 접속하지 못하면 SocketTimeoutException 이 난다.
            socket.connect(new InetSocketAddress(host, port), timeoutMs);
            // 응답 대기 시간을 정한다. 정하지 않으면 응답이 올 때까지 기한 없이 기다린다.
            socket.setSoTimeout(timeoutMs);
            var out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            var in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

            // 1편에서는 줄바꿈으로 메시지의 끝을 구분한다. 길이 헤더는 4편에서 쓴다.
            out.println("HELLO");
            String response = in.readLine();
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;
            System.out.println("Connect : " + host + ":" + port);
            System.out.println("Response: " + response + " (" + elapsedMs + " ms)");
        }
    }
}
