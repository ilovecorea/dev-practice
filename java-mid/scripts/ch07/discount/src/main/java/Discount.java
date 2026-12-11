// 중급 7편의 빌드 실습에 쓰는 클래스. 중급 6편의 Discount 와 같다(오버플로를 고친 코드).
public class Discount {
    public static int apply(int price, String grade) {
        if (price < 0) {
            throw new IllegalArgumentException("price must not be negative: " + price);
        }
        switch (grade) {
            case "VIP": return (int) ((long) price * 80 / 100);
            case "GOLD": return (int) ((long) price * 90 / 100);
            default: return price;
        }
    }
}
