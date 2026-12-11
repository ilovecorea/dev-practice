package com.example.link.mock;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.util.concurrent.Executors;

/**
 * 1편 "실습 환경 만들기"의 모의 대외 기관 서버다.
 * 요청 한 줄을 받으면 앞에 OK 를 붙인 응답 한 줄을 돌려주고 연결을 닫는다.
 *
 * 실행: ./gradlew -q installDist 로 빌드한 뒤
 *   java -cp 'build/install/link-practice/lib/*' com.example.link.mock.MockInstitution
 * 환경 변수: MOCK_PORT(기본 9100), MOCK_DELAY_MS(기본 0, 응답을 늦게 보낼 시간)
 */
// 대외 기관 대신 요청을 받아 응답하는 모의 서버. 요청 한 줄을 받아 응답 한 줄을 보낸다.
public class MockInstitution {

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("MOCK_PORT", "9100"));
        long delayMs = Long.parseLong(System.getenv().getOrDefault("MOCK_DELAY_MS", "0"));

        try (var server = new ServerSocket(port);
             // 연결마다 가상 스레드 하나에서 처리한다. 한 연결의 처리가 늦어도 다른 연결은 기다리지 않는다.
             var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            log("listening on port " + port + ", delay " + delayMs + " ms");
            while (true) {
                Socket socket = server.accept();
                executor.submit(() -> handle(socket, delayMs));
            }
        }
    }

    static void handle(Socket socket, long delayMs) {
        try (socket;
             var in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             var out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) {
            String request = in.readLine();
            log("recv " + socket.getRemoteSocketAddress() + " " + request);
            // 응답이 늦는 대외 기관을 흉내 낸다. 클라이언트의 응답 대기 시간보다 길게 주면 타임아웃을 볼 수 있다.
            Thread.sleep(delayMs);
            out.println("OK " + request);
            log("sent OK " + request);
        } catch (IOException | InterruptedException e) {
            log("error " + e);
        }
    }

    static void log(String message) {
        System.out.println(LocalTime.now().withNano(0) + " [mock] " + message);
    }
}
