import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

// 가상 사용자 수(users)만큼 스레드를 띄워 정해진 시간(seconds) 동안 요청을 반복하고,
// 처리량(TPS)과 응답 시간의 평균, 백분위, 최댓값을 출력한다.
// 사용: java LoadCheck.java <balance|transfer> <users> <seconds> [thinkMillis]
public class LoadCheck {
    static final HttpClient CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    public static void main(String[] args) throws Exception {
        String type = args[0];
        int users = Integer.parseInt(args[1]);
        int seconds = Integer.parseInt(args[2]);
        long think = args.length > 3 ? Long.parseLong(args[3]) : 0;

        List<Long> times = Collections.synchronizedList(new ArrayList<>());
        AtomicInteger errors = new AtomicInteger();
        long end = System.nanoTime() + seconds * 1_000_000_000L;

        List<Thread> workers = new ArrayList<>();
        for (int u = 0; u < users; u++) {
            workers.add(Thread.ofPlatform().start(() -> {
                while (System.nanoTime() < end) {
                    long start = System.nanoTime();
                    try {
                        int code = CLIENT.send(request(type), HttpResponse.BodyHandlers.discarding()).statusCode();
                        if (code != 200) errors.incrementAndGet();
                    } catch (Exception e) {
                        errors.incrementAndGet();
                    }
                    times.add(System.nanoTime() - start);
                    if (think > 0) sleep(think);
                }
            }));
        }
        for (Thread t : workers) t.join();

        List<Long> sorted = new ArrayList<>(times);
        Collections.sort(sorted);
        int n = sorted.size();
        double avg = sorted.stream().mapToLong(Long::longValue).average().orElse(0) / 1e6;
        System.out.printf("요청 %d건, 오류 %d건, TPS %.1f%n", n, errors.get(), n / (double) seconds);
        System.out.printf("평균 %.1fms, p50 %.1fms, p90 %.1fms, p95 %.1fms, p99 %.1fms, 최대 %.1fms%n",
                avg, pct(sorted, 50), pct(sorted, 90), pct(sorted, 95), pct(sorted, 99), sorted.get(n - 1) / 1e6);
    }

    // 정렬한 응답 시간에서 p 백분위 값을 고른다(nearest-rank 방식).
    static double pct(List<Long> sorted, double p) {
        int rank = (int) Math.ceil(p / 100.0 * sorted.size());
        return sorted.get(Math.max(rank, 1) - 1) / 1e6;
    }

    static HttpRequest request(String type) {
        ThreadLocalRandom r = ThreadLocalRandom.current();
        String a = "A%09d".formatted(r.nextInt(1, 100_001));
        if (type.equals("balance")) {
            return HttpRequest.newBuilder(URI.create("http://localhost:8085/accounts/" + a)).GET().build();
        }
        String b = "A%09d".formatted(r.nextInt(1, 100_001));
        String body = "{\"from\":\"%s\",\"to\":\"%s\",\"amount\":1000}".formatted(a, b);
        return HttpRequest.newBuilder(URI.create("http://localhost:8085/transfers"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build();
    }

    static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
