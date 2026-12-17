import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

// 거래 구분 코드. DB와 전문에는 code 를 저장하고, 코드 안에서는 enum 상수를 쓴다.
public enum TxType {

    DEPOSIT("01", "입금", 1),
    WITHDRAWAL("02", "출금", -1),
    TRANSFER_OUT("03", "이체출금", -1),
    TRANSFER_IN("04", "이체입금", 1);

    private static final Map<String, TxType> BY_CODE;

    static {
        Map<String, TxType> map = new HashMap<>();
        for (TxType type : values()) {
            map.put(type.code, type);
        }
        BY_CODE = Collections.unmodifiableMap(map);
    }

    private final String code;
    private final String label;
    private final int sign;

    TxType(String code, String label, int sign) {
        this.code = code;
        this.label = label;
        this.sign = sign;
    }

    public String code() { return code; }
    public String label() { return label; }

    // 잔액에 더할 금액. 입금 계열은 금액을 그대로,
    // 출금 계열은 부호를 바꿔 돌려준다.
    public BigDecimal signed(BigDecimal amount) {
        return sign > 0 ? amount : amount.negate();
    }

    public static TxType fromCode(String code) {
        TxType type = BY_CODE.get(code);
        if (type == null) {
            throw new IllegalArgumentException(
                    "알 수 없는 거래 구분 코드: " + code);
        }
        return type;
    }
}
