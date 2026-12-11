import java.time.Duration;

// 중급 10편 "Thread 빌더와 Duration 메서드" 절. 글에 실린 코드 그대로다.
public class NewApi {
    public static void main(String[] args) throws InterruptedException {
        Thread t = Thread.ofPlatform().name("batch-", 1).start(() -> System.out.println("실행: " + Thread.currentThread().getName()));
        t.join(Duration.ofSeconds(1));
        System.out.println("threadId = " + t.threadId());
        Thread.sleep(Duration.ofMillis(100));
    }
}
