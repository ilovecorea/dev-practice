import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

// 합계와 통계는 mapToLong 으로 기본 타입 스트림을 만든 뒤 구한다.
public class SumDemo {
    public static void main(String[] args) {
        List<Tx> txs = Tx.sample();

        System.out.println("sum         "
                + txs.stream().mapToLong(Tx::getAmount).sum());
        System.out.println("average     "
                + txs.stream().mapToLong(Tx::getAmount).average().getAsDouble());
        System.out.println("summary     "
                + txs.stream().mapToLong(Tx::getAmount).summaryStatistics());

        // reduce 로도 합계를 구할 수 있지만, 금액마다 Long 객체를 만든다.
        long sum = txs.stream().map(Tx::getAmount).reduce(0L, Long::sum);
        System.out.println("reduce      " + sum);

        // IntStream.rangeClosed: 1부터 5까지의 정수
        System.out.println("range       "
                + IntStream.rangeClosed(1, 5).boxed().collect(Collectors.toList()));
    }
}
