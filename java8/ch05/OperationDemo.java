import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

// 자주 쓰는 중간 연산과 최종 연산
public class OperationDemo {
    public static void main(String[] args) {
        List<Tx> txs = Tx.sample();

        System.out.println("distinct   : " + txs.stream().map(Tx::getAccountNo).distinct().collect(Collectors.toList()));
        System.out.println("sorted     : " + txs.stream()
                .sorted(Comparator.comparingLong(Tx::getAmount).reversed())
                .map(Tx::getAmount).collect(Collectors.toList()));
        System.out.println("skip/limit : " + txs.stream().skip(1).limit(2).collect(Collectors.toList()));

        List<List<String>> nested = Arrays.asList(Arrays.asList("D", "W"), Arrays.asList("T"));
        System.out.println("flatMap    : " + nested.stream().flatMap(List::stream).collect(Collectors.toList()));

        System.out.println("count      : " + txs.stream().filter(Tx::isDeposit).count());
        System.out.println("anyMatch   : " + txs.stream().anyMatch(tx -> tx.getAmount() >= 70_000L));
        System.out.println("allMatch   : " + txs.stream().allMatch(tx -> tx.getAmount() > 0));
        System.out.println("noneMatch  : " + txs.stream().noneMatch(tx -> tx.getAmount() < 0));

        Optional<Tx> max = txs.stream().max(Comparator.comparingLong(Tx::getAmount));
        System.out.println("max        : " + max.get());
        Optional<Tx> none = txs.stream().filter(tx -> tx.getAmount() > 1_000_000L).findFirst();
        System.out.println("findFirst  : " + none.isPresent());

        long sum = txs.stream().map(Tx::getAmount).reduce(0L, Long::sum);
        System.out.println("reduce     : " + sum);

        // 기본 타입 스트림: 박싱 없이 합계, 평균, 최댓값을 구한다.
        System.out.println("sum        : " + txs.stream().mapToLong(Tx::getAmount).sum());
        System.out.println("average    : " + txs.stream().mapToLong(Tx::getAmount).average().getAsDouble());
        System.out.println("summary    : " + txs.stream().mapToLong(Tx::getAmount).summaryStatistics());
        System.out.println("range      : " + IntStream.rangeClosed(1, 5).boxed().collect(Collectors.toList()));
    }
}
