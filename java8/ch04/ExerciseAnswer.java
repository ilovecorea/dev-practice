import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

// 연습 문제의 풀이
public class ExerciseAnswer {

    static List<Tx> filter(List<Tx> txs, Predicate<Tx> condition) {
        List<Tx> result = new ArrayList<>();
        for (Tx tx : txs) {
            if (condition.test(tx)) {
                result.add(tx);
            }
        }
        return result;
    }

    public static void main(String[] args) {
        List<Tx> txs = Tx.sample();

        // 1. 람다 세 개를 메서드 참조로 바꾼다.
        // s -> Long.parseLong(s)
        Function<String, Long> parse = Long::parseLong;
        // tx -> tx.getAmount()
        Function<Tx, Long> amount = Tx::getAmount;
        // () -> new ArrayList<Tx>()
        Supplier<List<Tx>> newList = ArrayList::new;
        System.out.println("1. " + parse.apply("500") + " "
                + amount.apply(txs.get(0)) + " " + newList.get());

        // 2. 입금이면서 3만 원 이상인 거래의 건수
        Predicate<Tx> isDeposit = Tx::isDeposit;
        Predicate<Tx> isLarge = tx -> tx.getAmount() >= 30_000L;
        System.out.println("2. " + filter(txs, isDeposit.and(isLarge)).size());

        // 3. 출금 거래: 입금 조건을 뒤집는다.
        System.out.println("3. " + filter(txs, isDeposit.negate()));

        // 4. 계좌번호를 꺼낸 뒤 뒤 세 자리를 가린다.
        Function<Tx, String> accountNo = Tx::getAccountNo;
        Function<String, String> mask = no -> no.substring(0, 4) + "***";
        System.out.println("4. " + accountNo.andThen(mask).apply(txs.get(0)));

        // 5. 계좌번호순, 계좌번호가 같으면 금액이 큰 순서
        List<Tx> sorted = new ArrayList<>(txs);
        sorted.sort(Comparator.comparing(Tx::getAccountNo)
                .thenComparing(Comparator.comparingLong(Tx::getAmount).reversed()));
        System.out.println("5. " + sorted);
    }
}
