import java.util.concurrent.CompletableFuture;

// 중급 11편 "Java 21의 state()와 resultNow()" 절. 글에 실린 코드 그대로다.
public class State {
    public static void main(String[] args) {
        CompletableFuture<String> ok = CompletableFuture.completedFuture("정상");
        CompletableFuture<String> failed = CompletableFuture.failedFuture(new IllegalStateException("실패"));
        CompletableFuture<String> running = new CompletableFuture<>();

        System.out.println(ok.state() + " " + ok.resultNow());
        System.out.println(failed.state() + " " + failed.exceptionNow());
        System.out.println(running.state());
        try {
            running.resultNow();
        } catch (IllegalStateException e) {
            System.out.println("resultNow: " + e);
        }
    }
}
