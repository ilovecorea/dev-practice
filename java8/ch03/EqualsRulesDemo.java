import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

// equals 규약을 하나씩 어긴 클래스와 고친 클래스로, 비교 결과가 어떻게 달라지는지 확인한다.
public class EqualsRulesDemo {

    // 반사성: 자기 자신과 비교한 rate.equals(rate) 는 항상 true 여야 한다.
    // value 에 NaN(0.0 / 0.0 처럼 숫자 하나로 정할 수 없는 계산 결과)이 들어 있으면,
    // NaN == NaN 은 항상 false 이므로 rate.equals(rate) 도 false 가 된다.
    static final class Rate {
        final double value;

        Rate(double value) { this.value = value; }

        @Override
        public boolean equals(Object o) {
            // 올바른 코드: return o instanceof Rate && Double.compare(value, ((Rate) o).value) == 0;
            return o instanceof Rate && value == ((Rate) o).value;
        }

        @Override
        public int hashCode() { return Double.hashCode(value); }
    }

    // 올바른 코드: double 은 Double.compare 로 비교하고, hashCode 도 같은 기준인 Double.hashCode 로 만든다.
    static final class FixedRate {
        final double value;

        FixedRate(double value) { this.value = value; }

        @Override
        public boolean equals(Object o) {
            return o instanceof FixedRate && Double.compare(value, ((FixedRate) o).value) == 0;
        }

        @Override
        public int hashCode() { return Double.hashCode(value); }
    }

    // 추이성: 차이가 1원 이하이면 같다고 판정하면 a=b, b=c 인데 a≠c 가 된다.
    static final class Amount {
        final long won;

        Amount(long won) { this.won = won; }

        @Override
        public boolean equals(Object o) {
            // 올바른 코드: return o instanceof Amount && won == ((Amount) o).won;
            return o instanceof Amount && Math.abs(won - ((Amount) o).won) <= 1;
        }

        @Override
        public int hashCode() { return 0; }

        @Override
        public String toString() { return String.valueOf(won); }
    }

    // 올바른 코드: equals 는 값이 정확히 같을 때만 true 다. 오차를 허용하는 비교는 별도 메서드로 만든다.
    static final class FixedAmount {
        final long won;

        FixedAmount(long won) { this.won = won; }

        boolean isCloseTo(FixedAmount other) { return Math.abs(won - other.won) <= 1; }

        @Override
        public boolean equals(Object o) {
            return o instanceof FixedAmount && won == ((FixedAmount) o).won;
        }

        @Override
        public int hashCode() { return Long.hashCode(won); }

        @Override
        public String toString() { return String.valueOf(won); }
    }

    // 일관성: 객체 밖의 값(기준일)에 따라 equals 결과가 바뀐다.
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
            // 올바른 코드: return code.equals(other.code) && expireDate.equals(other.expireDate);
            return code.equals(other.code) && expireDate.compareTo(today) >= 0;
        }

        @Override
        public int hashCode() { return code.hashCode(); }
    }

    // 올바른 코드: equals 는 객체의 필드만 비교하고, 기준일에 따라 바뀌는 판정은 별도 메서드로 만든다.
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

    // null-아님: null 검사 없이 getClass 를 호출하면 equals(null) 이 예외를 던진다.
    static final class Branch {
        final String code;

        Branch(String code) { this.code = code; }

        @Override
        public boolean equals(Object o) {
            // 올바른 코드: return o instanceof Branch && code.equals(((Branch) o).code);
            if (getClass() != o.getClass()) {
                return false;
            }
            return code.equals(((Branch) o).code);
        }

        @Override
        public int hashCode() { return code.hashCode(); }
    }

    // 올바른 코드: instanceof 는 o 가 null 이면 false 이므로 null 검사를 따로 하지 않아도 된다.
    static final class FixedBranch {
        final String code;

        FixedBranch(String code) { this.code = code; }

        @Override
        public boolean equals(Object o) {
            return o instanceof FixedBranch && code.equals(((FixedBranch) o).code);
        }

        @Override
        public int hashCode() { return code.hashCode(); }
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
        Rate rate = new Rate(Double.NaN);
        List<Rate> rates = new ArrayList<>();
        rates.add(rate);
        Set<Rate> rateSet = new HashSet<>();
        rateSet.add(rate);
        System.out.println("[반사성] rate.equals(rate): " + rate.equals(rate));
        System.out.println("[반사성] list.contains: " + rates.contains(rate) + ", list.remove: " + rates.remove(rate));
        System.out.println("[반사성] set.contains: " + rateSet.contains(rate));
        FixedRate fixedRate = new FixedRate(Double.NaN);
        List<FixedRate> fixedRates = new ArrayList<>();
        fixedRates.add(fixedRate);
        System.out.println("[반사성 고침] list.contains: " + fixedRates.contains(fixedRate));

        Amount a = new Amount(100), b = new Amount(101), c = new Amount(102);
        System.out.println("[추이성] a=b: " + a.equals(b) + ", b=c: " + b.equals(c) + ", a=c: " + a.equals(c));
        System.out.println("[추이성] a, b, c 순서: " + distinct(Arrays.asList(a, b, c)));
        System.out.println("[추이성] b, a, c 순서: " + distinct(Arrays.asList(b, a, c)));
        FixedAmount fa = new FixedAmount(100), fb = new FixedAmount(101), fc = new FixedAmount(102);
        System.out.println("[추이성 고침] a, b, c 순서: " + distinct(Arrays.asList(fa, fb, fc)));
        System.out.println("[추이성 고침] b, a, c 순서: " + distinct(Arrays.asList(fb, fa, fc)));
        System.out.println("[추이성 고침] a.isCloseTo(b): " + fa.isCloseTo(fb));

        Coupon coupon = new Coupon("WELCOME", "2026-12-31");
        List<Coupon> coupons = new ArrayList<>();
        coupons.add(coupon);
        System.out.println("[일관성] 기준일 " + today + ": " + coupons.contains(new Coupon("WELCOME", "2026-12-31")));
        today = "2027-01-01";
        System.out.println("[일관성] 기준일 " + today + ": " + coupons.contains(new Coupon("WELCOME", "2026-12-31")));
        List<FixedCoupon> fixedCoupons = new ArrayList<>();
        fixedCoupons.add(new FixedCoupon("WELCOME", "2026-12-31"));
        FixedCoupon target = new FixedCoupon("WELCOME", "2026-12-31");
        System.out.println("[일관성 고침] 기준일 " + today + ": " + fixedCoupons.contains(target)
                + ", 유효: " + target.isValid(today));

        Branch branch = new Branch("001");
        try {
            System.out.println("[null-아님] " + Objects.equals(branch, null));
        } catch (NullPointerException e) {
            System.out.println("[null-아님] Objects.equals(branch, null): NullPointerException");
        }
        System.out.println("[null-아님 고침] Objects.equals(branch, null): " + Objects.equals(new FixedBranch("001"), null));
    }
}
