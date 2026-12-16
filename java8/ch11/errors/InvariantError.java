import java.util.ArrayList;
import java.util.List;

// List<Deposit> 는 List<Tx> 가 아니므로 대입할 수 없다.
public class InvariantError {

    static class Tx {}
    static class Deposit extends Tx {}

    static int count(List<Tx> txs) {
        return txs.size();
    }

    public static void main(String[] args) {
        List<Deposit> deposits = new ArrayList<>();
        count(deposits);
    }
}
