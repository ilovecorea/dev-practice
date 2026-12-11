import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// 중급 10편 "Java 21의 ExecutorService 종료" 절. 글에 실린 코드 그대로다.
public class Auto {
    public static void main(String[] args) {
        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
            for (int i = 1; i <= 3; i++) {
                int no = i;
                pool.submit(() -> System.out.println("작업 " + no + ": " + Thread.currentThread().getName()));
            }
        }
        System.out.println("모든 작업 종료");
    }
}
