import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

// Collectors 로 결과를 리스트, 집합, 맵, 문자열로 모은다.
public class CollectorsDemo {
    public static void main(String[] args) {
        List<Tx> txs = Tx.sample();

        Set<String> accounts = txs.stream().map(Tx::getAccountNo).collect(Collectors.toSet());
        System.out.println("toSet           : " + accounts.size() + "개");

        String joined = txs.stream().map(Tx::getAccountNo).distinct().sorted()
                .collect(Collectors.joining(", ", "[", "]"));
        System.out.println("joining         : " + joined);

        // groupingBy: 계좌별 거래 목록. TreeMap 을 지정해 키 순서를 고정한다.
        Map<String, List<Tx>> byAccount = txs.stream()
                .collect(Collectors.groupingBy(Tx::getAccountNo, TreeMap::new, Collectors.toList()));
        System.out.println("groupingBy      : " + byAccount);

        // groupingBy + 다른 Collector: 계좌별 건수, 합계, 금액 목록
        Map<String, Long> countByAccount = txs.stream()
                .collect(Collectors.groupingBy(Tx::getAccountNo, TreeMap::new, Collectors.counting()));
        System.out.println("counting        : " + countByAccount);

        Map<String, Long> sumByAccount = txs.stream()
                .collect(Collectors.groupingBy(Tx::getAccountNo, TreeMap::new, Collectors.summingLong(Tx::getAmount)));
        System.out.println("summingLong     : " + sumByAccount);

        Map<String, List<Long>> amountsByAccount = txs.stream()
                .collect(Collectors.groupingBy(Tx::getAccountNo, TreeMap::new,
                        Collectors.mapping(Tx::getAmount, Collectors.toList())));
        System.out.println("mapping         : " + amountsByAccount);

        // partitioningBy: 조건이 참인 것과 거짓인 것으로 나눈다.
        Map<Boolean, Long> depositOrNot = txs.stream()
                .collect(Collectors.partitioningBy(Tx::isDeposit, Collectors.summingLong(Tx::getAmount)));
        System.out.println("partitioningBy  : " + depositOrNot);

        // toMap: 키가 겹치면 세 번째 인자로 값을 합친다.
        Map<String, Long> balance = txs.stream()
                .collect(Collectors.toMap(
                        Tx::getAccountNo,
                        tx -> tx.isDeposit() ? tx.getAmount() : -tx.getAmount(),
                        Long::sum,
                        TreeMap::new));
        System.out.println("toMap           : " + balance);
    }
}
