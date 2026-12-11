package com.example.javamid.ch09;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 중급 9편 "실습용 모의 서버" 절. JDK에 들어 있는 HttpServer 로 만든 모의 서버다.
 *
 * <pre>
 *   GET  /accounts/1001   200 과 계좌 정보 JSON
 *   POST /transfers       201 과 받은 요청 본문
 *   GET  /slow            3초 뒤 200
 *   GET  /error           500 과 오류 JSON
 *   GET  /old             302 와 Location: /accounts/1001
 * </pre>
 *
 * 글에서는 터미널 하나에서 이 서버를 8080 포트로 띄워 두고, 다른 터미널에서 예제를 실행한다.
 * 이 프로젝트의 예제는 외부 주소나 정해진 포트에 기대지 않도록, 예제마다 start(0) 으로 빈 포트에 서버를 띄우고
 * 끝나면 닫는다. 그래서 글의 코드와 달리 주소를 server.url("/accounts/1001") 로 만든다.
 * 글처럼 서버만 따로 띄우려면 이 클래스의 main 을 실행한다(기본 포트 8080).
 *
 * <pre>
 *   ./gradlew -q run -Pexample=ch09.MockServer
 *   curl -i http://127.0.0.1:8080/accounts/1001
 * </pre>
 */
public class MockServer implements AutoCloseable {
    private final HttpServer server;
    private final ExecutorService executor;
    /** 요청을 보낸 클라이언트 쪽 포트. 포트 하나가 연결 하나다. Reuse 예제가 연결 수를 셀 때 쓴다(글에는 없다). */
    private final Set<Integer> clientPorts = ConcurrentHashMap.newKeySet();

    private MockServer(HttpServer server, ExecutorService executor) {
        this.server = server;
        this.executor = executor;
    }

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        MockServer mock = start(port);
        System.out.println("모의 서버 시작: " + mock.url(""));
    }

    /** 127.0.0.1 의 지정한 포트에서 서버를 시작한다. 포트에 0을 넘기면 비어 있는 포트를 쓴다. */
    public static MockServer start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        // 이 줄이 없으면 HttpServer 는 요청을 한 번에 하나씩 처리한다. /slow 에 동시 요청을 보내는 예제에 필요하다.
        ExecutorService executor = Executors.newFixedThreadPool(10);
        MockServer mock = new MockServer(server, executor);

        mock.route("/accounts/1001", ex -> send(ex, 200,
                "{\"id\":\"1001\",\"owner\":\"홍길동\",\"balance\":50000}"));
        mock.route("/transfers", ex -> {
            String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            System.out.println(ex.getRequestMethod() + " /transfers " + body);
            send(ex, 201, "{\"result\":\"OK\",\"request\":" + body + "}");
        });
        mock.route("/slow", ex -> {
            sleep(3000);
            send(ex, 200, "{\"result\":\"late\"}");
        });
        mock.route("/error", ex -> send(ex, 500, "{\"error\":\"internal\"}"));
        mock.route("/old", ex -> {
            ex.getResponseHeaders().add("Location", "/accounts/1001");
            ex.sendResponseHeaders(302, -1);   // -1 은 본문이 없다는 뜻이다.
            ex.close();
        });
        server.setExecutor(executor);
        server.start();
        return mock;
    }

    /** 경로에 처리기를 등록한다. 처리기를 부르기 전에 클라이언트 쪽 포트를 기록한다. */
    private void route(String path, HttpHandler handler) {
        server.createContext(path, ex -> {
            clientPorts.add(ex.getRemoteAddress().getPort());
            handler.handle(ex);
        });
    }

    /** 이 서버의 주소에 경로를 붙여 돌려준다. 예: http://127.0.0.1:51234/accounts/1001 */
    public String url(String path) {
        return "http://127.0.0.1:" + server.getAddress().getPort() + path;
    }

    /** 지금까지 요청이 들어온 연결의 수. */
    public int connections() {
        return clientPorts.size();
    }

    /** 서버를 멈추고 요청을 처리하던 스레드도 끝낸다. /slow 처럼 기다리던 처리기는 인터럽트를 받는다. */
    @Override
    public void close() {
        server.stop(0);
        executor.shutdownNow();
    }

    static void send(HttpExchange ex, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        ex.sendResponseHeaders(status, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.close();
    }

    static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
