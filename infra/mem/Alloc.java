import java.util.ArrayList;
import java.util.List;

public class Alloc {
    public static void main(String[] args) throws Exception {
        Runtime rt = Runtime.getRuntime();
        System.out.printf("CPU %d개, 최대 힙 %dMB%n", rt.availableProcessors(), rt.maxMemory() / 1024 / 1024);
        List<byte[]> list = new ArrayList<>();
        for (int mb = 50; ; mb += 50) {
            byte[] b = new byte[50 * 1024 * 1024];
            java.util.Arrays.fill(b, (byte) 1);
            list.add(b);
            System.out.printf("%dMB 할당%n", mb);
            Thread.sleep(200);
        }
    }
}
