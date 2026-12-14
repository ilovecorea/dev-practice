// 추상 메서드가 둘이면 함수형 인터페이스가 아니다.
@FunctionalInterface
public interface TwoMethods {
    long fee(long amount);
    long tax(long amount);
}
