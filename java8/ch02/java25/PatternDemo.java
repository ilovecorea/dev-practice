import java.util.List;

// Java 16의 instanceof 패턴, Java 17의 sealed, Java 21의 switch 패턴과 record 패턴
public class PatternDemo {

    sealed interface Tx permits Deposit, Withdrawal, Transfer {}
    record Deposit(String no, long amount) implements Tx {}
    record Withdrawal(String no, long amount) implements Tx {}
    record Transfer(String from, String to, long amount) implements Tx {}

    static String describe(Tx tx) {
        return switch (tx) {
            case Deposit d -> d.no() + " 입금 " + d.amount();
            case Withdrawal w -> w.no() + " 출금 " + w.amount();
            case Transfer(String from, String to, long amount) ->
                    from + " → " + to + " 이체 " + amount;
        };
    }

    static long delta(Object tx) {
        if (tx instanceof Deposit d && d.amount() > 0) {
            return d.amount();
        }
        if (tx instanceof Withdrawal w) {
            return -w.amount();
        }
        return 0L;
    }

    public static void main(String[] args) {
        List<Tx> txs = List.of(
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
