import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

// 거래 구분 enum 으로 잔액을 계산하고, switch, EnumMap, EnumSet 을 사용한다.
public class EnumUseDemo {

    static String describe(TxType type) {
        switch (type) {
            case DEPOSIT:
            case TRANSFER_IN:
                return "입금 계열";
            case WITHDRAWAL:
            case TRANSFER_OUT:
                return "출금 계열";
            default:
                throw new IllegalStateException("처리하지 않은 거래 구분: " + type);
        }
    }

    public static void main(String[] args) {
        // DB에서 읽은 거래 4건: 코드 값, 금액
        String[][] rows = {
                {"01", "30000"}, {"02", "10000"}, {"03", "5000"}, {"01", "2000"} };

        BigDecimal balance = BigDecimal.ZERO;
        Map<TxType, Integer> counts = new EnumMap<>(TxType.class);
        for (String[] row : rows) {
            TxType type = TxType.fromCode(row[0]);
            BigDecimal signed = type.signed(new BigDecimal(row[1]));
            balance = balance.add(signed);
            counts.merge(type, 1, Integer::sum);
            System.out.println(row[0] + " " + type + " " + describe(type)
                    + " " + signed + " -> 잔액 " + balance);
        }
        System.out.println("EnumMap  " + counts);

        Set<TxType> outgoing = EnumSet.of(TxType.TRANSFER_OUT, TxType.WITHDRAWAL);
        System.out.println("EnumSet  " + outgoing + ", 03 포함 = "
                + outgoing.contains(TxType.fromCode("03")));
    }
}
