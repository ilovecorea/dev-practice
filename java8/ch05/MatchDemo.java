import java.util.Comparator;
import java.util.List;
import java.util.Optional;

// 개수를 세고, 조건을 확인하고, 원소 하나를 찾는 최종 연산
public class MatchDemo {
    public static void main(String[] args) {
        List<Tx> txs = Tx.sample();

        long count = txs.stream().filter(Tx::isDeposit).count();
        System.out.println("count       " + count);

        System.out.println("anyMatch    "
                + txs.stream().anyMatch(tx -> tx.getAmount() >= 70_000L));
        System.out.println("allMatch    "
                + txs.stream().allMatch(tx -> tx.getAmount() > 0));
        System.out.println("noneMatch   "
                + txs.stream().noneMatch(tx -> tx.getAmount() < 0));

        // max, findFirst 는 원소가 없을 수 있으므로 Optional 을 반환한다.
        Optional<Tx> max = txs.stream()
                .max(Comparator.comparingLong(Tx::getAmount));
        System.out.println("max         " + max.get());

        Optional<Tx> none = txs.stream()
                .filter(tx -> tx.getAmount() > 1_000_000L)
                .findFirst();
        System.out.println("findFirst   " + none.isPresent());
    }
}
