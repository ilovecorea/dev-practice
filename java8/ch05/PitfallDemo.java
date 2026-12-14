import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

// 스트림을 쓸 때 실행 중에 만나는 예외
public class PitfallDemo {
    public static void main(String[] args) {
        List<Tx> txs = Tx.sample();

        // 1. 스트림은 한 번만 쓸 수 있다.
        Stream<Tx> stream = txs.stream();
        stream.count();
        try {
            stream.count();
        } catch (IllegalStateException e) {
            System.out.println("1. 재사용      : " + e.getMessage());
        }

        // 2. toMap 은 키가 겹치면 예외를 던진다.
        try {
            txs.stream().collect(Collectors.toMap(Tx::getAccountNo, Tx::getAmount));
        } catch (IllegalStateException e) {
            System.out.println("2. 키 중복     : " + e.getMessage());
        }

        // 3. toMap 은 값이 null 이면 예외를 던진다.
        List<String> codes = Arrays.asList("D", "W", "X");
        Map<String, String> labels = new HashMap<>();
        labels.put("D", "입금");
        labels.put("W", "출금");
        try {
            codes.stream().collect(Collectors.toMap(c -> c, c -> labels.get(c)));
        } catch (NullPointerException e) {
            System.out.println("3. null 값     : NullPointerException");
        }

        // 4. 스트림을 만든 원본 컬렉션을 스트림 안에서 바꾸면 예외가 난다.
        List<String> list = new ArrayList<>(codes);
        try {
            list.stream().forEach(c -> {
                if (c.equals("X")) {
                    list.remove(c);
                }
            });
        } catch (RuntimeException e) {
            System.out.println("4. 원본 변경   : " + e.getClass().getSimpleName());
        }

        // 5. Collectors.toList() 가 돌려주는 리스트는 바꿀 수 있다.
        List<String> collected = codes.stream().collect(Collectors.toList());
        collected.add("T");
        System.out.println("5. toList 결과 : " + collected + " " + collected.getClass().getSimpleName());
    }
}
