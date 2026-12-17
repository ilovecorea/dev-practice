import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

// Commons Lang 의 EqualsBuilder, HashCodeBuilder 에 비교할 필드를 하나씩 넘긴다.
public final class CommonsRate {
    private final String code;
    private final double rate;

    public CommonsRate(String code, double rate) {
        this.code = code;
        this.rate = rate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CommonsRate)) {
            return false;
        }
        CommonsRate other = (CommonsRate) o;
        return new EqualsBuilder()
                .append(code, other.code)
                .append(rate, other.rate)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37).append(code).append(rate).toHashCode();
    }
}
