import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

// 외부 가격 시스템을 흉내 내는 서버. POST /delay?ms=5000 으로 응답 지연을 바꾼다.
public class PriceServer {
    static volatile long delayMs = 50;

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(9090), 0);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.createContext("/price", ex -> {
            try { Thread.sleep(delayMs); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            byte[] body = "1000".getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(200, body.length);
            ex.getResponseBody().write(body);
            ex.close();
        });
        server.createContext("/delay", ex -> {
            String q = ex.getRequestURI().getQuery();
            delayMs = Long.parseLong(q.substring(q.indexOf('=') + 1));
            byte[] body = ("delayMs=" + delayMs).getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(200, body.length);
            ex.getResponseBody().write(body);
            ex.close();
        });
        server.start();
        System.out.println("price-server started on 9090");
    }
}
