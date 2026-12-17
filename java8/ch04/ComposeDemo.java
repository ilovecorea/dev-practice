import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

// Predicate 와 Function 의 default 메서드로 조건과 함수를 조합한다.
public class ComposeDemo {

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

        // Predicate: and, or, negate
        Predicate<Tx> isDeposit = Tx::isDeposit;
        Predicate<Tx> isLarge = tx -> tx.getAmount() >= 20_000L;
        System.out.println("입금                  " + filter(txs, isDeposit));
        System.out.println("2만 원 이상           " + filter(txs, isLarge));
        System.out.println("and                   "
                + filter(txs, isDeposit.and(isLarge)));
        System.out.println("or                    "
                + filter(txs, isDeposit.or(isLarge)));
        System.out.println("negate                "
                + filter(txs, isDeposit.negate()));

        // Function: andThen 은 앞의 함수를 먼저,
        // compose 는 인자로 넘긴 함수를 먼저 실행한다.
        Function<String, String> trim = String::trim;
        Function<String, String> upper = String::toUpperCase;
        Function<String, Integer> length = String::length;
        System.out.println("trim                  [" + trim.apply("  kim  ") + "]");
        System.out.println("andThen(upper)        ["
                + trim.andThen(upper).apply("  kim  ") + "]");
        System.out.println("andThen(length)       "
                + trim.andThen(upper).andThen(length).apply("  kim  "));

        Function<Integer, Integer> plus1 = x -> x + 1;
        Function<Integer, Integer> times2 = x -> x * 2;
        System.out.println("plus1.andThen(times2) "
                + plus1.andThen(times2).apply(3));
        System.out.println("plus1.compose(times2) "
                + plus1.compose(times2).apply(3));
    }
}
