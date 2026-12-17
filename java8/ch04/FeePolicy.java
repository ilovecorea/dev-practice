// 추상 메서드가 하나뿐인 인터페이스는 람다로 구현할 수 있다.
@FunctionalInterface
public interface FeePolicy {
    long fee(long amount);

    // default 메서드와 static 메서드는 추상 메서드가 아니므로
    // 개수에 들어가지 않는다.
    default FeePolicy plus(long extra) {
        return amount -> fee(amount) + extra;
    }

    static FeePolicy free() {
        return amount -> 0L;
    }
}
