import java.util.Objects;

// JDK 의 Objects 로 직접 작성한다.
// double 은 Double.compare 와 Double.hashCode 로 다룬다.
public final class ObjectsRate {
    private final String code;
    private final double rate;

    public ObjectsRate(String code, double rate) {
        this.code = code;
        this.rate = rate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ObjectsRate)) {
            return false;
        }
        ObjectsRate other = (ObjectsRate) o;
        return Objects.equals(code, other.code)
                && Double.compare(rate, other.rate) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(code, rate);
    }
}
