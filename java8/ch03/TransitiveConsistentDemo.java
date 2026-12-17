import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

// 추이성과 일관성 규약을 어긴 클래스와 고친 클래스(Fixed 로 시작)를 비교한다.
public class TransitiveConsistentDemo {

    // 추이성 위반: 차이가 1원 이하이면 같다고 판정한다.
    static final class Amount {
        final long won;

        Amount(long won) { this.won = won; }

        @Override
        public boolean equals(Object o) {
            return o instanceof Amount && Math.abs(won - ((Amount) o).won) <= 1;
        }

        @Override
        public int hashCode() { return 0; }

        @Override
        public String toString() { return String.valueOf(won); }
    }

    // 고침: equals 는 값이 정확히 같을 때만 true 이고,
    // 오차 비교는 별도 메서드로 한다.
    static final class FixedAmount {
        final long won;

        FixedAmount(long won) { this.won = won; }

        boolean isCloseTo(FixedAmount other) {
            return Math.abs(won - other.won) <= 1;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof FixedAmount && won == ((FixedAmount) o).won;
        }

        @Override
        public int hashCode() { return Long.hashCode(won); }

        @Override
        public String toString() { return String.valueOf(won); }
    }

    // 일관성 위반: 객체 밖의 값(기준일)에 따라 equals 결과가 바뀐다.
    static String today = "2026-12-16";

    static final class Coupon {
        final String code;
        final String expireDate;

        Coupon(String code, String expireDate) {
            this.code = code;
            this.expireDate = expireDate;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Coupon)) {
                return false;
            }
            Coupon other = (Coupon) o;
            return code.equals(other.code) && expireDate.compareTo(today) >= 0;
        }

        @Override
        public int hashCode() { return code.hashCode(); }
    }

    // 고침: equals 는 필드만 비교하고, 기준일에 따른 판정은 별도 메서드로 한다.
    static final class FixedCoupon {
        final String code;
        final String expireDate;

        FixedCoupon(String code, String expireDate) {
            this.code = code;
            this.expireDate = expireDate;
        }

        boolean isValid(String date) { return expireDate.compareTo(date) >= 0; }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof FixedCoupon)) {
                return false;
            }
            FixedCoupon other = (FixedCoupon) o;
            return code.equals(other.code) && expireDate.equals(other.expireDate);
        }

        @Override
        public int hashCode() { return Objects.hash(code, expireDate); }
    }

    // 목록에 없는 값만 넣는다. 같은 값인지는 contains 가 equals 로 판정한다.
    static <T> List<T> distinct(List<T> values) {
        List<T> result = new ArrayList<>();
        for (T v : values) {
            if (!result.contains(v)) {
                result.add(v);
            }
        }
        return result;
    }

    public static void main(String[] args) {
        Amount a = new Amount(100), b = new Amount(101), c = new Amount(102);
        System.out.println("[추이성] a=b: " + a.equals(b) + ", b=c: " + b.equals(c)
                + ", a=c: " + a.equals(c));
        System.out.println("[추이성] a, b, c 순서: "
                + distinct(Arrays.asList(a, b, c)));
        System.out.println("[추이성] b, a, c 순서: "
                + distinct(Arrays.asList(b, a, c)));
        FixedAmount fa = new FixedAmount(100), fb = new FixedAmount(101),
                fc = new FixedAmount(102);
        System.out.println("[추이성 고침] a, b, c 순서: "
                + distinct(Arrays.asList(fa, fb, fc)));
        System.out.println("[추이성 고침] b, a, c 순서: "
                + distinct(Arrays.asList(fb, fa, fc)));
        System.out.println("[추이성 고침] a.isCloseTo(b): " + fa.isCloseTo(fb));

        Coupon coupon = new Coupon("WELCOME", "2026-12-31");
        List<Coupon> coupons = new ArrayList<>();
        coupons.add(coupon);
        System.out.println("[일관성] 기준일 " + today + ": "
                + coupons.contains(new Coupon("WELCOME", "2026-12-31")));
        today = "2027-01-01";
        System.out.println("[일관성] 기준일 " + today + ": "
                + coupons.contains(new Coupon("WELCOME", "2026-12-31")));
        List<FixedCoupon> fixedCoupons = new ArrayList<>();
        fixedCoupons.add(new FixedCoupon("WELCOME", "2026-12-31"));
        FixedCoupon target = new FixedCoupon("WELCOME", "2026-12-31");
        System.out.println("[일관성 고침] 기준일 " + today + ": "
                + fixedCoupons.contains(target)
                + ", 유효: " + target.isValid(today));
    }
}
