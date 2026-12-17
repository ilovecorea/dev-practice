import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

// Java 9 이후에 추가된 스트림 연산을 Java 8의 API로 대체한다.
public class MissingOpsDemo {
    public static void main(String[] args) {
        List<Tx> txs = Tx.sample();
        List<Integer> numbers = Arrays.asList(1, 2, 3, 10, 4, 5);

        // 1. Stream.toList() (Java 16) → collect(Collectors.toList())
        List<Long> amounts = txs.stream()
                .map(Tx::getAmount)
                .collect(Collectors.toList());
        System.out.println("toList: " + amounts);

        // 2. Collectors.toUnmodifiableList() (Java 10)
        //    → collectingAndThen 으로 감싼다.
        List<Long> fixed = txs.stream().map(Tx::getAmount)
                .collect(Collectors.collectingAndThen(Collectors.toList(),
                        Collections::unmodifiableList));
        try {
            fixed.add(1L);
        } catch (UnsupportedOperationException e) {
            System.out.println("toUnmodifiableList: add 는 "
                    + "UnsupportedOperationException");
        }

        // 3. takeWhile (Java 9) → 조건이 깨지면 멈추는 반복문
        List<Integer> taken = new ArrayList<>();
        for (Integer n : numbers) {
            if (n >= 10) {
                break;
            }
            taken.add(n);
        }
        System.out.println("takeWhile(n < 10): " + taken);

        // 4. dropWhile (Java 9) → 조건이 깨진 뒤부터 모으는 반복문
        List<Integer> dropped = new ArrayList<>();
        boolean dropping = true;
        for (Integer n : numbers) {
            if (dropping && n < 10) {
                continue;
            }
            dropping = false;
            dropped.add(n);
        }
        System.out.println("dropWhile(n < 10): " + dropped);

        // 5. Stream.iterate(seed, hasNext, next) (Java 9) → iterate 와 limit
        List<Integer> powers = Stream.iterate(1, n -> n * 2)
                .limit(5)
                .collect(Collectors.toList());
        System.out.println("iterate + limit: " + powers);

        // 6. Stream.ofNullable(x) (Java 9) → 삼항 연산자
        String memo = null;
        Stream<String> s = memo == null ? Stream.empty() : Stream.of(memo);
        System.out.println("ofNullable: " + s.count());

        // 7. Optional.stream() (Java 9) → isPresent 로 거르고 get
        List<Optional<String>> owners = Arrays.asList(Optional.of("kim"),
                Optional.empty(), Optional.of("lee"));
        List<String> present = owners.stream()
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());
        System.out.println("Optional.stream: " + present);

        // 8. Collectors.filtering (Java 9) → filter 를 먼저 하면
        //    조건에 맞는 거래가 없는 계좌는 맵에서 빠진다.
        Map<String, Long> filterFirst = txs.stream()
                .filter(tx -> tx.getAmount() >= 30_000L)
                .collect(Collectors.groupingBy(Tx::getAccountNo, TreeMap::new,
                        Collectors.counting()));
        System.out.println("filter 먼저: " + filterFirst);

        //    빠지면 안 될 때는 그룹 안에서 조건에 맞는 것만 센다.
        Map<String, Long> filterInGroup = txs.stream()
                .collect(Collectors.groupingBy(Tx::getAccountNo, TreeMap::new,
                        Collectors.summingLong(
                                tx -> tx.getAmount() >= 30_000L ? 1L : 0L)));
        System.out.println("그룹 안에서 세기: " + filterInGroup);

        // 9. Collectors.teeing (Java 12) → 스트림을 두 번 만든다.
        long count = txs.stream().count();
        long sum = txs.stream().mapToLong(Tx::getAmount).sum();
        System.out.println("teeing(건수, 합계): " + count + ", " + sum);
    }
}
