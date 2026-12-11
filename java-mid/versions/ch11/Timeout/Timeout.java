import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

// 중급 11편 "orTimeout과 completeOnTimeout" 절. 글에 실린 코드 그대로다.
public class Timeout {
    public static void main(String[] args) throws InterruptedException {
        long start = System.nanoTime();
        try {
            CompletableFuture.supplyAsync(() -> slow("대외 기관 응답"))
                    .orTimeout(1, TimeUnit.SECONDS)
                    .join();
        } catch (Exception e) {
            System.out.printf("orTimeout: %s (%.1f초)%n", e, (System.nanoTime() - start) / 1e9);
        }

        start = System.nanoTime();
        String value = CompletableFuture.supplyAsync(() -> slow("대외 기관 응답"))
                .completeOnTimeout("기본값", 1, TimeUnit.SECONDS)
                .join();
        System.out.printf("completeOnTimeout: %s (%.1f초)%n", value, (System.nanoTime() - start) / 1e9);
        Thread.sleep(2500);
    }

    static String slow(String value) {
        try { Thread.sleep(3000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        System.out.println("시간 초과 뒤에도 작업은 끝까지 실행: " + value);
        return value;
    }
}
