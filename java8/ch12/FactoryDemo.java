// 생성자로 만드는 클래스와 정적 팩터리 메서드만 둔 Money 에 같은 값을 넘긴다.
public class FactoryDemo {

    // 나쁜 코드: 생성자를 두 개 두었고, 문자열 생성자에는 음수 검사가 빠졌다.
    static class LooseMoney {
        final long amount;

        LooseMoney(long amount) {
            if (amount < 0) {
                throw new IllegalArgumentException(
                        "금액은 0 이상이어야 합니다: " + amount);
            }
            this.amount = amount;
        }

        LooseMoney(String text) {
            this.amount = Long.parseLong(text.replace(",", "").trim());
        }
    }

    public static void main(String[] args) {
        System.out.println("나쁜 코드: " + new LooseMoney("-1,500").amount + "원");
        try {
            Money.parse("-1,500");
        } catch (IllegalArgumentException e) {
            System.out.println("고친 코드: " + e.getMessage());
        }

        Money a = Money.won(30000);
        Money b = Money.parse("1,500");
        System.out.println(a + " + " + b + " = " + a.plus(b));
        System.out.println("won(0) == ZERO: " + (Money.won(0) == Money.ZERO));
    }
}
