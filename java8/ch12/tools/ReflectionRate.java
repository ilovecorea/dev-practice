import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

// 리플렉션으로 모든 필드를 비교한다. 필드를 추가해도 고칠 곳이 없지만,
// 호출할 때마다 리플렉션을 쓴다.
public final class ReflectionRate {
    private final String code;
    private final double rate;

    public ReflectionRate(String code, double rate) {
        this.code = code;
        this.rate = rate;
    }

    @Override
    public boolean equals(Object o) {
        return EqualsBuilder.reflectionEquals(this, o);
    }

    @Override
    public int hashCode() {
        return HashCodeBuilder.reflectionHashCode(this);
    }
}
