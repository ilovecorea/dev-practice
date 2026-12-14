import java.util.ArrayList;
import java.util.List;

// 힙이 가득 찰 때까지 객체를 남긴다.
public class HeapOomDemo {
    public static void main(String[] args) {
        List<byte[]> kept = new ArrayList<>();
        while (true) {
            kept.add(new byte[1024 * 1024]);
        }
    }
}
