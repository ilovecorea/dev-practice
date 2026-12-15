import java.net.URI;
import java.net.http.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.*;

/** 이자 조회(DP3001)를 동시에 요청하고 응답을 종류별로 센다. */
public class ConcurrentCall {
    public static void main(String[] args) throws Exception {
        String url = args.length > 0 ? args[0] : "http://localhost:8080/tx.do";
        String body = "txCode=DP3001&acctNo=12012345678902&baseDt=20270101";
        HttpClient client = HttpClient.newHttpClient();
        Pattern days = Pattern.compile("\"days\":(-?\\d+)");
        Map<String, Integer> count = new ConcurrentSkipListMap<>();
        ExecutorService pool = Executors.newFixedThreadPool(16);
        List<Future<?>> list = new ArrayList<>();
        for (int i = 0; i < 400; i++) {
            list.add(pool.submit(() -> {
                HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                        .header("Content-Type", "application/x-www-form-urlencoded")
                        .POST(HttpRequest.BodyPublishers.ofString(body)).build();
                String key;
                try {
                    HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
                    Matcher m = days.matcher(res.body());
                    key = "HTTP " + res.statusCode() + (m.find() ? ", days=" + m.group(1) : "");
                } catch (Exception e) {
                    key = e.getClass().getSimpleName();
                }
                count.merge(key, 1, Integer::sum);
                return null;
            }));
        }
        for (Future<?> f : list) f.get();
        pool.shutdown();
        count.forEach((k, v) -> System.out.println(v + "\t" + k));
    }
}
