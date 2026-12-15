// 3편: AntPathMatcher 에 백트래킹이 많이 일어나는 패턴을 넣고, 경로가 길어질 때 처리 시간을 측정한다.
import org.springframework.core.SpringVersion;
import org.springframework.util.AntPathMatcher;

public class Redos {
    public static void main(String[] args) {
        System.out.println("Spring " + SpringVersion.getVersion());
        AntPathMatcher matcher = new AntPathMatcher();
        String pattern = "/files/{name:((a+)+)+b}";
        for (int n : new int[] {20, 22, 24, 26}) {
            String path = "/files/" + "a".repeat(n) + "c";
            long start = System.nanoTime();
            try {
                boolean result = matcher.match(pattern, path);
                System.out.printf("n=%d match=%s %d ms%n", n, result, (System.nanoTime() - start) / 1_000_000);
            } catch (RuntimeException e) {
                System.out.printf("n=%d %s: %s %d ms%n", n, e.getClass().getSimpleName(), e.getMessage(), (System.nanoTime() - start) / 1_000_000);
            }
        }
    }
}
