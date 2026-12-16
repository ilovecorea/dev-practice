import java.util.ArrayList;
import java.util.List;

// ? extends 로 받은 목록에는 값을 넣을 수 없다.
public class ExtendsAddError {

    static class Tx {}
    static class Deposit extends Tx {}

    static void add(List<? extends Tx> txs) {
        txs.add(new Deposit());
    }

    public static void main(String[] args) {
        add(new ArrayList<Deposit>());
    }
}
