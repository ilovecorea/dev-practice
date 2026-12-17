import java.util.Arrays;
import java.util.List;

// Java 8: instanceof 로 확인한 뒤 형 변환하고,
// 하위 타입은 if 문으로 하나씩 확인한다.
public class PatternDemo {

    // sealed 가 없으므로, 다른 패키지에서 구현하지 못하게
    // package-private 으로 둔다.
    interface Tx {}

    static final class Deposit implements Tx {
        final String no;
        final long amount;
        Deposit(String no, long amount) { this.no = no; this.amount = amount; }
    }

    static final class Withdrawal implements Tx {
        final String no;
        final long amount;
        Withdrawal(String no, long amount) { this.no = no; this.amount = amount; }
    }

    static final class Transfer implements Tx {
        final String from;
        final String to;
        final long amount;
        Transfer(String from, String to, long amount) {
            this.from = from;
            this.to = to;
            this.amount = amount;
        }
    }

    static String describe(Tx tx) {
        if (tx instanceof Deposit) {
            Deposit d = (Deposit) tx;
            return d.no + " 입금 " + d.amount;
        }
        if (tx instanceof Withdrawal) {
            Withdrawal w = (Withdrawal) tx;
            return w.no + " 출금 " + w.amount;
        }
        if (tx instanceof Transfer) {
            Transfer t = (Transfer) tx;
            return t.from + " → " + t.to + " 이체 " + t.amount;
        }
        // 컴파일러가 빠진 타입을 알려 주지 않으므로, 모르는 타입은 예외로 드러낸다.
        throw new IllegalStateException(
                "처리하지 않은 거래 타입: " + tx.getClass().getName());
    }

    static long delta(Object tx) {
        if (tx instanceof Deposit && ((Deposit) tx).amount > 0) {
            return ((Deposit) tx).amount;
        }
        if (tx instanceof Withdrawal) {
            return -((Withdrawal) tx).amount;
        }
        return 0L;
    }

    public static void main(String[] args) {
        List<Tx> txs = Arrays.asList(
                new Deposit("110-001", 30_000L),
                new Withdrawal("110-001", 10_000L),
                new Transfer("110-001", "110-002", 5_000L));
        long sum = 0L;
        for (Tx tx : txs) {
            System.out.println(describe(tx));
            sum += delta(tx);
        }
        System.out.println("증감 합계 = " + sum);
    }
}
