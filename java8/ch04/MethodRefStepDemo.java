import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

// 같은 동작을 익명 클래스, 람다, 줄인 람다, 메서드 참조로 쓰고
// 결과가 같은지 출력한다.
public class MethodRefStepDemo {

    // 조건에 맞는 거래만 고른다. 5편의 filter 와 같은 일을 한다.
    static List<Tx> filter(List<Tx> txs, Predicate<Tx> condition) {
        List<Tx> result = new ArrayList<>();
        for (Tx tx : txs) {
            if (condition.test(tx)) {
                result.add(tx);
            }
        }
        return result;
    }

    // 거래마다 값을 하나씩 꺼낸다. 5편의 map 과 같은 일을 한다.
    static <R> List<R> map(List<Tx> txs, Function<Tx, R> mapper) {
        List<R> result = new ArrayList<>();
        for (Tx tx : txs) {
            result.add(mapper.apply(tx));
        }
        return result;
    }

    // 리스트를 복사해 정렬한다. 원본은 그대로 둔다.
    static List<Tx> sorted(List<Tx> txs, Comparator<Tx> comparator) {
        List<Tx> copy = new ArrayList<>(txs);
        copy.sort(comparator);
        return copy;
    }

    public static void main(String[] args) {
        List<Tx> txs = Tx.sample();

        System.out.println("1. Predicate<Tx>: 입금 거래만 고른다");
        Predicate<Tx> p1 = new Predicate<Tx>() {
            @Override
            public boolean test(Tx tx) {
                return tx.isDeposit();
            }
        };
        Predicate<Tx> p2 = (Tx tx) -> { return tx.isDeposit(); };
        Predicate<Tx> p3 = tx -> tx.isDeposit();
        Predicate<Tx> p4 = Tx::isDeposit;
        System.out.println("  익명 클래스  " + filter(txs, p1));
        System.out.println("  람다         " + filter(txs, p2));
        System.out.println("  줄인 람다    " + filter(txs, p3));
        System.out.println("  메서드 참조  " + filter(txs, p4));

        System.out.println("2. Function<Tx, String>: 계좌번호를 꺼낸다");
        Function<Tx, String> f1 = tx -> tx.getAccountNo();
        Function<Tx, String> f2 = Tx::getAccountNo;
        System.out.println("  줄인 람다    " + map(txs, f1));
        System.out.println("  메서드 참조  " + map(txs, f2));

        System.out.println("3. Comparator<Tx>: 금액 순으로 정렬한다");
        Comparator<Tx> c1 = (a, b) -> Long.compare(a.getAmount(), b.getAmount());
        Comparator<Tx> c2 = Comparator.comparingLong(tx -> tx.getAmount());
        Comparator<Tx> c3 = Comparator.comparingLong(Tx::getAmount);
        System.out.println("  람다                       "
                + map(sorted(txs, c1), Tx::getAmount));
        System.out.println("  comparingLong(람다)        "
                + map(sorted(txs, c2), Tx::getAmount));
        System.out.println("  comparingLong(메서드 참조) "
                + map(sorted(txs, c3), Tx::getAmount));

        System.out.println("4. p4.test(tx) 는 tx.isDeposit() 을 호출한다");
        for (Tx tx : txs.subList(0, 3)) {
            System.out.println("  " + tx + "  p4.test=" + p4.test(tx)
                    + "  isDeposit=" + tx.isDeposit());
        }
    }
}
