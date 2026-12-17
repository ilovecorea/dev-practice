import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

// 반사성과 null-아님 규약을 어긴 클래스와 고친 클래스(Fixed 로 시작)를 비교한다.
public class ReflexiveNullDemo {

    // 반사성 위반: NaN == NaN 은 항상 false 라서
    // rate.equals(rate) 도 false 가 된다.
    static final class Rate {
        final double value;

        Rate(double value) { this.value = value; }

        @Override
        public boolean equals(Object o) {
            return o instanceof Rate && value == ((Rate) o).value;
        }

        @Override
        public int hashCode() { return Double.hashCode(value); }
    }

    // 고침: double 은 Double.compare 로 비교한다.
    static final class FixedRate {
        final double value;

        FixedRate(double value) { this.value = value; }

        @Override
        public boolean equals(Object o) {
            return o instanceof FixedRate
                    && Double.compare(value, ((FixedRate) o).value) == 0;
        }

        @Override
        public int hashCode() { return Double.hashCode(value); }
    }

    // null-아님 위반: null 검사 없이 o.getClass() 를 호출한다.
    static final class Branch {
        final String code;

        Branch(String code) { this.code = code; }

        @Override
        public boolean equals(Object o) {
            if (getClass() != o.getClass()) {
                return false;
            }
            return code.equals(((Branch) o).code);
        }

        @Override
        public int hashCode() { return code.hashCode(); }
    }

    // 고침: instanceof 는 o 가 null 이면 false 다.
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

    public static void main(String[] args) {
        Rate rate = new Rate(Double.NaN);
        List<Rate> rates = new ArrayList<>();
        rates.add(rate);
        Set<Rate> rateSet = new HashSet<>();
        rateSet.add(rate);
        System.out.println("[반사성] rate.equals(rate): " + rate.equals(rate));
        System.out.println("[반사성] list.contains: " + rates.contains(rate)
                + ", list.remove: " + rates.remove(rate));
        System.out.println("[반사성] set.contains: " + rateSet.contains(rate));
        FixedRate fixedRate = new FixedRate(Double.NaN);
        List<FixedRate> fixedRates = new ArrayList<>();
        fixedRates.add(fixedRate);
        System.out.println("[반사성 고침] list.contains: "
                + fixedRates.contains(fixedRate));

        Branch branch = new Branch("001");
        try {
            System.out.println("[null-아님] " + Objects.equals(branch, null));
        } catch (NullPointerException e) {
            System.out.println("[null-아님] Objects.equals(branch, null): "
                    + "NullPointerException");
        }
        System.out.println("[null-아님 고침] Objects.equals(branch, null): "
                + Objects.equals(new FixedBranch("001"), null));
    }
}
