import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// 와일드카드: 읽기만 하는 매개변수는 ? extends,
// 넣기만 하는 매개변수는 ? super 로 받는다.
public class WildcardDemo {

    static class Tx {
        final BigDecimal amount;
        Tx(String amount) { this.amount = new BigDecimal(amount); }
        @Override public String toString() {
            return getClass().getSimpleName() + "(" + amount + ")";
        }
    }

    static class Deposit extends Tx {
        Deposit(String amount) { super(amount); }
    }

    static class Withdrawal extends Tx {
        Withdrawal(String amount) { super(amount); }
    }

    // List<Deposit>, List<Withdrawal>, List<Tx> 를 모두 받아
    // 금액을 더한다(읽기만 한다).
    static BigDecimal total(List<? extends Tx> txs) {
        BigDecimal sum = BigDecimal.ZERO;
        for (Tx tx : txs) {
            sum = sum.add(tx.amount);
        }
        return sum;
    }

    // List<Deposit>, List<Tx>, List<Object> 에 입금 거래를 넣는다(넣기만 한다).
    static void addOpeningDeposit(List<? super Deposit> target) {
        target.add(new Deposit("10000"));
    }

    public static void main(String[] args) {
        List<Deposit> deposits = new ArrayList<>(
                Arrays.asList(new Deposit("30000"), new Deposit("5000")));
        List<Withdrawal> withdrawals = Arrays.asList(new Withdrawal("2000"));
        System.out.println("입금 합계 = " + total(deposits));
        System.out.println("출금 합계 = " + total(withdrawals));

        List<Tx> all = new ArrayList<>();
        addOpeningDeposit(all);
        addOpeningDeposit(deposits);
        System.out.println("all = " + all + ", deposits = " + deposits);
    }
}
