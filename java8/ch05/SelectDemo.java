import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

// 원소를 고르고 정렬하는 중간 연산
public class SelectDemo {
    public static void main(String[] args) {
        List<Tx> txs = Tx.sample();

        // distinct: 같은 값은 하나만 남긴다.
        List<String> accounts = txs.stream()
                .map(Tx::getAccountNo)
                .distinct()
                .collect(Collectors.toList());
        System.out.println("distinct    " + accounts);

        // sorted: 금액이 큰 순서로 정렬한다.
        List<Long> amounts = txs.stream()
                .sorted(Comparator.comparingLong(Tx::getAmount).reversed())
                .map(Tx::getAmount)
                .collect(Collectors.toList());
        System.out.println("sorted      " + amounts);

        // skip, limit: 첫 1건을 건너뛰고 2건만 남긴다.
        List<Tx> page = txs.stream()
                .skip(1)
                .limit(2)
                .collect(Collectors.toList());
        System.out.println("skip/limit  " + page);
    }
}
