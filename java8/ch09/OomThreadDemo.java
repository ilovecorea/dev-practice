import java.util.ArrayList;
import java.util.List;

// 작업 스레드에서 OutOfMemoryError 가 발생해도 다른 스레드는 계속 실행된다.
public class OomThreadDemo {
    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> {
            List<byte[]> kept = new ArrayList<>();
            while (true) {
                kept.add(new byte[1024 * 1024]);
            }
        }, "worker");
        worker.start();
        worker.join();
        System.out.println("worker 가 끝난 뒤에도 main 은 실행 중");
    }
}
