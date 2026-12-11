// 중급 1편 "@FunctionalInterface" 절.
// @FunctionalInterface 를 붙인 인터페이스에 추상 메서드를 하나 더 추가하면 컴파일 오류가 발생한다.
public class TwoAbstractMethods {
    @FunctionalInterface
    interface Discount {
        int apply(int price);

        int max();   // 추상 메서드가 둘이 된다.
    }
}
