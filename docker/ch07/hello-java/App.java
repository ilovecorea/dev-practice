import com.sun.net.httpserver.HttpServer;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;

public class App {
    public static void main(String[] args) throws Exception {
        String message = System.getenv().getOrDefault("MESSAGE", "hello");
        String host = InetAddress.getLocalHost().getHostName();
        Path countFile = Path.of("/data/count");
        Files.createDirectories(countFile.getParent());

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", exchange -> {
            long count = 1;
            if (Files.exists(countFile)) {
                count = Long.parseLong(Files.readString(countFile).trim()) + 1;
            }
            Files.writeString(countFile, Long.toString(count));

            byte[] body = (message + " from " + host + " (" + count + ")\n").getBytes();
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        System.out.println("listening on 8080");
    }
}
