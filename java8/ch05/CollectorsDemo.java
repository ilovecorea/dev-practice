import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

// Collectors 로 결과를 집합, 문자열, 맵으로 모은다.
public class CollectorsDemo {
    public static void main(String[] args) {
        List<Tx> txs = Tx.sample();

        Set<String> accounts = txs.stream()
                .map(Tx::getAccountNo)
                .collect(Collectors.toSet());
        System.out.println("toSet    " + accounts.size() + "개");

        String joined = txs.stream().map(Tx::getAccountNo).distinct().sorted()
                .collect(Collectors.joining(", ", "[", "]"));
        System.out.println("joining  " + joined);

        // toMap: 계좌별 잔액 증감.
        // 키가 겹치면 세 번째 인자(Long::sum)로 값을 더한다.
        Map<String, Long> balance = txs.stream()
                .collect(Collectors.toMap(
                        Tx::getAccountNo,
                        tx -> tx.isDeposit() ? tx.getAmount() : -tx.getAmount(),
                        Long::sum,
                        TreeMap::new));
        System.out.println("toMap    " + balance);
    }
}
