import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.Socket;

// 사용법: java Connect.java <호스트> <포트> [연결 시간 초과 ms] [읽기 시간 초과 ms]
public class Connect {
    public static void main(String[] args) throws Exception {
        String host = args[0];
        int port = Integer.parseInt(args[1]);
        int connectTimeout = args.length > 2 ? Integer.parseInt(args[2]) : 0;
        int readTimeout = args.length > 3 ? Integer.parseInt(args[3]) : 0;
        long start = System.nanoTime();
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress(host, port), connectTimeout);
            System.out.printf("연결 성공 %dms%n", (System.nanoTime() - start) / 1_000_000);
            s.setSoTimeout(readTimeout);
            InputStream in = s.getInputStream();
            System.out.println("읽은 값: " + in.read());
        } catch (Exception e) {
            System.out.printf("%s: %s (%dms)%n", e.getClass().getName(), e.getMessage(), (System.nanoTime() - start) / 1_000_000);
        }
    }
}
