// 중급 6편 "테스트 작성과 실행" 절. 글에서 처음 만든 코드다.
// 1억 원처럼 큰 가격을 넣으면 price * 80 이 int 범위를 넘어 음수가 된다. MemberNestedTest 의 largePrice 가 이 버그를 찾는다.
// 고치려면 두 case 를 아래처럼 바꾼다("테스트로 찾은 오버플로" 절).
//     case "VIP": return (int) ((long) price * 80 / 100);
//     case "GOLD": return (int) ((long) price * 90 / 100);
public class Discount {
    public static int apply(int price, String grade) {
        if (price < 0) {
            throw new IllegalArgumentException("price must not be negative: " + price);
        }
        switch (grade) {
            case "VIP": return price * 80 / 100;
            case "GOLD": return price * 90 / 100;
            default: return price;
        }
    }
}
