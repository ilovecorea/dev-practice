import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

// 스레드 풀의 스레드는 재사용되므로, ThreadLocal 을 지우지 않으면
// 다음 요청이 이전 요청의 값을 읽는다.
public class ThreadLocalDemo {

    static final ThreadLocal<String> USER = new ThreadLocal<>();

    static void handle(String user, boolean cleanUp) {
        if (user != null) {
            USER.set(user);                       // 로그인한 요청만 사용자를 넣는다
        }
        try {
            System.out.println(Thread.currentThread().getName()
                    + " 요청(" + user + ") 처리 사용자 = " + USER.get());
        } finally {
            if (cleanUp) {
                USER.remove();
            }
        }
    }

    static void run(boolean cleanUp) throws InterruptedException {
        // WAS 의 요청 스레드 하나라고 하자
        ExecutorService pool = Executors.newSingleThreadExecutor();
        pool.submit(() -> handle("kim", cleanUp));
        // 로그인하지 않은 요청
        pool.submit(() -> handle(null, cleanUp));
        pool.shutdown();
        pool.awaitTermination(5, TimeUnit.SECONDS);
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("== remove 없음");
        run(false);
        System.out.println("== finally 에서 remove");
        run(true);
    }
}
