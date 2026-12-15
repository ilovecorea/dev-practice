// 1초마다 도메인을 해석해 시각과 IP를 출력한다. 사용법: java Resolve.java <도메인> <횟수>
import java.net.InetAddress;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

public class Resolve {
    public static void main(String[] args) throws Exception {
        String host = args[0];
        int count = Integer.parseInt(args[1]);
        System.out.println("networkaddress.cache.ttl=" + java.security.Security.getProperty("networkaddress.cache.ttl"));
        for (int i = 0; i < count; i++) {
            String ip;
            try {
                ip = InetAddress.getByName(host).getHostAddress();
            } catch (Exception e) {
                ip = e.toString();
            }
            System.out.println(LocalTime.now().truncatedTo(ChronoUnit.SECONDS) + " " + ip);
            Thread.sleep(1000);
        }
    }
}
