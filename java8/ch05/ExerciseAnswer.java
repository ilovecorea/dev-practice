import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

// 연습 문제의 풀이
public class ExerciseAnswer {
    public static void main(String[] args) {
        List<Tx> txs = Tx.sample();

        // 1. 출금 거래의 금액 목록
        List<Long> withdrawals = txs.stream()
                .filter(tx -> !tx.isDeposit())
                .map(Tx::getAmount)
                .collect(Collectors.toList());
        System.out.println("1. " + withdrawals);

        // 2. 5만 원 이상인 거래의 건수
        long count = txs.stream()
                .filter(tx -> tx.getAmount() >= 50_000L)
                .count();
        System.out.println("2. " + count);

        // 3. 계좌 110-001 의 입금 합계
        long sum = txs.stream()
                .filter(tx -> tx.getAccountNo().equals("110-001"))
                .filter(Tx::isDeposit)
                .mapToLong(Tx::getAmount)
                .sum();
        System.out.println("3. " + sum);

        // 4. 출금이 있는 계좌번호를 중복 없이 정렬해 쉼표로 잇는다.
        String accounts = txs.stream()
                .filter(tx -> !tx.isDeposit())
                .map(Tx::getAccountNo)
                .distinct()
                .sorted()
                .collect(Collectors.joining(", "));
        System.out.println("4. " + accounts);

        // 5. 계좌별 출금 합계
        Map<String, Long> withdrawalByAccount = txs.stream()
                .filter(tx -> !tx.isDeposit())
                .collect(Collectors.groupingBy(Tx::getAccountNo, TreeMap::new,
                        Collectors.summingLong(Tx::getAmount)));
        System.out.println("5. " + withdrawalByAccount);
    }
}
