import java.math.BigDecimal;
import java.math.RoundingMode;

// 생성자를 감추고 정적 팩터리 메서드로 금액 객체를 만든다.
public final class Money {

    public static final Money ZERO = new Money(BigDecimal.ZERO);

    private final BigDecimal amount;

    private Money(BigDecimal amount) {
        this.amount = amount.setScale(0, RoundingMode.UNNECESSARY);
    }

    // 원 단위 정수 금액. 0이면 새 객체를 만들지 않고 ZERO 를 돌려준다.
    public static Money won(long amount) {
        if (amount < 0) {
            throw new IllegalArgumentException(
                    "금액은 0 이상이어야 합니다: " + amount);
        }
        return amount == 0 ? ZERO : new Money(BigDecimal.valueOf(amount));
    }

    // 전문이나 화면에서 받은 문자열 금액. 쉼표를 지우고 읽는다.
    public static Money parse(String text) {
        return won(Long.parseLong(text.replace(",", "").trim()));
    }

    public Money plus(Money other) {
        return new Money(amount.add(other.amount));
    }

    @Override
    public String toString() {
        return String.format("%,d원", amount.longValue());
    }
}
