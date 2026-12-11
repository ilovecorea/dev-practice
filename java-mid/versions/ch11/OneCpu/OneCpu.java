import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ForkJoinPool;

// 중급 11편 "CPU 2개 이하 환경의 공용 풀" 절.
// -XX:ActiveProcessorCount=1 로 JVM이 인식하는 CPU 수를 1개로 바꿔, CPU를 적게 할당한 컨테이너와 같은 상황을 만든다.
//  - Java 11, 17, 21: 공용 풀의 병렬 수준이 1이면 실행기를 지정하지 않은 Async 작업마다 새 스레드(Thread-0, Thread-1 …)를 만든다.
//  - Java 25: 공용 풀 스레드 하나가 작업을 모두 실행한다.
// JVM 옵션이 필요한 예제라 Gradle/Maven 빌드에는 넣지 않고 여기에만 둔다.
public class OneCpu {
    public static void main(String[] args) {
        System.out.println("CPU " + Runtime.getRuntime().availableProcessors()
                + "개, 공용 풀 병렬 수준 " + ForkJoinPool.getCommonPoolParallelism());
        for (int i = 0; i < 3; i++) {
            CompletableFuture.runAsync(() -> System.out.println(Thread.currentThread().getName())).join();
        }
    }
}
