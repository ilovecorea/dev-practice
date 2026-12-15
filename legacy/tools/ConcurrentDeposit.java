import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 같은 계좌에 입금(DP2001)을 동시에 요청하고 응답 코드와 메시지를 종류별로 센다.
 * 사용: java tools/ConcurrentDeposit.java [주소] [요청 수] [동시 요청 수]
 */
public class ConcurrentDeposit {
    public static void main(String[] args) throws Exception {
        String url = args.length > 0 ? args[0] : "http://localhost:8080/tx.do";
        int total = args.length > 1 ? Integer.parseInt(args[1]) : 100;
        int threads = args.length > 2 ? Integer.parseInt(args[2]) : 16;
        String body = "txCode=DP2001&acctNo=11012345678901&txAmt=1000";
        HttpClient client = HttpClient.newHttpClient();
        Pattern rspCd = Pattern.compile("\"rspCd\":\"(\\w+)\"");
        Pattern rspMsg = Pattern.compile("\"rspMsg\":\"([^\"]*)\"");
        Map<String, Integer> count = new ConcurrentSkipListMap<>();
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        List<Future<?>> list = new ArrayList<>();
        for (int i = 0; i < total; i++) {
            list.add(pool.submit(() -> {
                HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                        .header("Content-Type", "application/x-www-form-urlencoded")
                        .POST(HttpRequest.BodyPublishers.ofString(body)).build();
                String key;
                try {
                    HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
                    Matcher m = rspCd.matcher(res.body());
                    key = "HTTP " + res.statusCode() + (m.find() ? ", rspCd=" + m.group(1) : "");
                    Matcher msg = rspMsg.matcher(res.body());
                    if (msg.find()) {
                        // 메시지는 첫 줄만 쓴다. 줄마다 다른 값이 들어가면 종류별로 셀 수 없다.
                        key += ", " + msg.group(1).split("\\\\n")[0];
                    }
                } catch (Exception e) {
                    key = e.getClass().getSimpleName();
                }
                count.merge(key, 1, Integer::sum);
                return null;
            }));
        }
        for (Future<?> f : list) {
            f.get();
        }
        pool.shutdown();
        count.forEach((k, v) -> System.out.println(v + "\t" + k));
    }
}
