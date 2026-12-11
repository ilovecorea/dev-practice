// 중급 7편 "프리뷰 기능을 사용한 코드의 빌드" 절.
// switch 의 기본형 패턴(case int p)은 Java 25에서 프리뷰 기능이다. --enable-preview 없이 컴파일하면 오류가 발생한다.
// --enable-preview 를 컴파일과 실행에 넘겼을 때의 결과는 versions/ch07/Preview 에 있다.
public class PriceBand {
    public static String of(int price) {
        return switch (price) {
            case 0 -> "무료";
            case int p when p < 10_000 -> "만 원 미만";
            case int p -> "만 원 이상";
        };
    }
}
