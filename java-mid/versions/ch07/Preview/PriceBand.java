// 중급 7편 "프리뷰 기능을 사용한 코드의 빌드" 절. switch 의 기본형 패턴은 Java 25에서 프리뷰 기능이다.
public class PriceBand {
    public static String of(int price) {
        return switch (price) {
            case 0 -> "무료";
            case int p when p < 10_000 -> "만 원 미만";
            case int p -> "만 원 이상";
        };
    }
}
