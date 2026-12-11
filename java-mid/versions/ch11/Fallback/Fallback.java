import java.util.concurrent.CompletableFuture;

// 중급 11편 "Java 17의 exceptionallyCompose" 절. 글에 실린 코드 그대로다.
public class Fallback {
    public static void main(String[] args) {
        String result = CompletableFuture.supplyAsync(() -> call("주 서버"))
                .exceptionallyCompose(e -> {
                    System.out.println("주 서버 실패: " + e.getCause().getMessage());
                    return CompletableFuture.supplyAsync(() -> call("예비 서버"));
                })
                .join();
        System.out.println(result);
    }

    static String call(String server) {
        if (server.equals("주 서버")) {
            throw new IllegalStateException("연결 거부");
        }
        return server + " 응답";
    }
}
