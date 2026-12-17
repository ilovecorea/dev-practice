import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

// groupingBy 로 계좌별로 묶고, 묶음마다 집계한다.
// TreeMap 을 지정해 키 순서를 고정한다.
public class GroupingDemo {
    public static void main(String[] args) {
        List<Tx> txs = Tx.sample();

        // 계좌별 거래 목록
        Map<String, List<Tx>> byAccount = txs.stream()
                .collect(Collectors.groupingBy(Tx::getAccountNo, TreeMap::new,
                        Collectors.toList()));
        System.out.println("groupingBy      " + byAccount);

        // 계좌별 건수
        Map<String, Long> countByAccount = txs.stream()
                .collect(Collectors.groupingBy(Tx::getAccountNo, TreeMap::new,
                        Collectors.counting()));
        System.out.println("counting        " + countByAccount);

        // 계좌별 합계
        Map<String, Long> sumByAccount = txs.stream()
                .collect(Collectors.groupingBy(Tx::getAccountNo, TreeMap::new,
                        Collectors.summingLong(Tx::getAmount)));
        System.out.println("summingLong     " + sumByAccount);

        // 계좌별 금액 목록
        Map<String, List<Long>> amountsByAccount = txs.stream()
                .collect(Collectors.groupingBy(Tx::getAccountNo, TreeMap::new,
                        Collectors.mapping(Tx::getAmount, Collectors.toList())));
        System.out.println("mapping         " + amountsByAccount);

        // partitioningBy: 입금(true)과 출금(false)으로 나눠 합계를 구한다.
        Map<Boolean, Long> depositOrNot = txs.stream()
                .collect(Collectors.partitioningBy(Tx::isDeposit,
                        Collectors.summingLong(Tx::getAmount)));
        System.out.println("partitioningBy  " + depositOrNot);
    }
}
