import java.util.Arrays;
import java.util.List;

// 실습에 쓰는 거래 내역. 3편의 방식으로 작성한 불변 클래스이고, 5편에서도 쓴다.
public final class Tx {
    private final String accountNo;
    private final String type;      // D: 입금, W: 출금
    private final long amount;

    public Tx(String accountNo, String type, long amount) {
        this.accountNo = accountNo;
        this.type = type;
        this.amount = amount;
    }

    public String getAccountNo() { return accountNo; }
    public String getType() { return type; }
    public long getAmount() { return amount; }
    public boolean isDeposit() { return "D".equals(type); }

    @Override
    public String toString() {
        return accountNo + ":" + type + ":" + amount;
    }

    public static List<Tx> sample() {
        return Arrays.asList(
                new Tx("110-001", "D", 30_000L),
                new Tx("110-002", "D", 50_000L),
                new Tx("110-001", "W", 10_000L),
                new Tx("110-003", "D", 5_000L),
                new Tx("110-002", "W", 20_000L),
                new Tx("110-001", "D", 70_000L));
    }
}
