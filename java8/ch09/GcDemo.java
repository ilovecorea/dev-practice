import java.util.ArrayList;
import java.util.List;

// 짧게 쓰고 버리는 객체와 오래 남는 객체를 함께 만들어 Young GC 와 Full GC 를 일으킨다.
public class GcDemo {
    public static void main(String[] args) {
        List<byte[]> kept = new ArrayList<>();
        for (int i = 0; i < 300; i++) {
            byte[] temp = new byte[1024 * 1024];      // 1MB, 곧 버려진다.
            if (i % 10 == 0) {
                kept.add(new byte[1024 * 1024]);      // 1MB, 끝까지 남는다.
            }
            temp[0] = 1;
        }
        System.out.println("남긴 객체 " + kept.size() + "MB");
    }
}
