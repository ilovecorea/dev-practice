import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

// 거래 구분 코드를 enum 으로 다룬다: 코드 변환, switch, EnumMap, EnumSet, ordinal.
public class EnumDemo {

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
        String[][] rows = { {"01", "30000"}, {"02", "10000"}, {"03", "5000"}, {"01", "2000"} };

        BigDecimal balance = BigDecimal.ZERO;
        Map<TxType, Integer> counts = new EnumMap<>(TxType.class);
        for (String[] row : rows) {
            TxType type = TxType.fromCode(row[0]);
            balance = balance.add(type.signed(new BigDecimal(row[1])));
            counts.merge(type, 1, Integer::sum);
        }
        System.out.println("잔액 = " + balance);
        System.out.println("건수 = " + counts);

        Set<TxType> outgoing = EnumSet.of(TxType.WITHDRAWAL, TxType.TRANSFER_OUT);
        System.out.println("출금 제한 대상 = " + outgoing + ", 03 포함 = " + outgoing.contains(TxType.fromCode("03")));
        System.out.println(TxType.TRANSFER_IN.label() + " -> " + describe(TxType.TRANSFER_IN));

        for (TxType type : TxType.values()) {
            System.out.println(type.ordinal() + " " + type.name() + " " + type.code());
        }

        System.out.println(TxType.valueOf("DEPOSIT").label());
        try {
            TxType.valueOf("01");
        } catch (IllegalArgumentException e) {
            System.out.println("valueOf: " + e.getMessage());
        }
        try {
            TxType.fromCode("99");
        } catch (IllegalArgumentException e) {
            System.out.println("fromCode: " + e.getMessage());
        }
    }
}
