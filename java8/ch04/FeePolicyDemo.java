public class FeePolicyDemo {

    static long charge(long amount, FeePolicy policy) {
        return amount + policy.fee(amount);
    }

    public static void main(String[] args) {
        FeePolicy rate = amount -> amount / 1000;
        FeePolicy tiered = amount -> {
            if (amount >= 1_000_000L) {
                return 1_000L;
            }
            return 500L;
        };

        System.out.println("정률       : " + charge(1_500_000L, rate));
        System.out.println("구간       : " + charge(1_500_000L, tiered));
        System.out.println("면제       : " + charge(1_500_000L, FeePolicy.free()));
        System.out.println("정률 + 100 : " + charge(1_500_000L, rate.plus(100L)));
    }
}
