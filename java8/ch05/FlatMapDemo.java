import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

// map 은 람다가 반환한 값을 그대로 원소로 쓰고,
// flatMap 은 람다가 반환한 스트림에서 원소를 꺼내 하나의 스트림으로 잇는다.
public class FlatMapDemo {
    public static void main(String[] args) {
        // 고객마다 계좌 목록이 있다.
        List<List<String>> customers = Arrays.asList(
                Arrays.asList("110-001", "110-002"),
                Arrays.asList("220-001"),
                Arrays.asList("330-001", "330-002", "330-003"));

        // map: 고객 한 명이 값 하나(계좌 수)가 된다.
        List<Integer> counts = customers.stream()
                .map(accounts -> accounts.size())
                .collect(Collectors.toList());
        System.out.println("map: " + counts);

        // map 에 스트림을 반환하는 람다를 넘기면, 스트림 3개가 든 스트림이 된다.
        long streams = customers.stream()
                .map(accounts -> accounts.stream())
                .count();
        System.out.println("map 의 원소 수: " + streams);

        // flatMap: 고객마다 계좌 스트림을 만들고,
        // 그 스트림들을 이어 계좌를 원소로 하는 스트림 하나로 만든다.
        List<String> flat = customers.stream()
                .flatMap(accounts -> accounts.stream())
                .collect(Collectors.toList());
        System.out.println("flatMap: " + flat);
    }
}
