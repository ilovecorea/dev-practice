// HTTPS로 요청을 보내고 응답이나 오류를 출력한다. 사용법: java Fetch.java <주소>
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class Fetch {
    public static void main(String[] args) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest req = HttpRequest.newBuilder(URI.create(args[0])).build();
        try {
            HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
            System.out.print(res.statusCode() + " " + res.body());
        } catch (Exception e) {
            System.out.println(e);
            for (Throwable c = e.getCause(); c != null; c = c.getCause()) {
                System.out.println("  원인: " + c);
            }
        }
    }
}
