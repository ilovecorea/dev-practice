// 중급 9편 "Java 25의 응답 본문 크기 제한" 절. 글에 실린 코드 그대로다. 서버 없이 컴파일만 확인한다.
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;

public class Limit {
    public static void main(String[] args) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:8080/accounts/1001")).build();
        try (HttpClient client = HttpClient.newHttpClient()) {
            var response = client.send(request, BodyHandlers.limiting(BodyHandlers.ofString(), 20));
            System.out.println(response.statusCode() + " " + response.body());
        }
    }
}
