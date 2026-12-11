package com.example.rule;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 민법 제1000조, 제1003조, 제1009조에 따라 상속인별 법정상속분을 분수로 계산한다.
 *
 * <p>금융 업무 규정 실습 7편 "법정상속분 계산 클래스 만들기" 절에서 쓴다.
 *
 * <p>실습에 필요한 부분만 옮겼다. 4촌 이내의 방계혈족, 최근친 우선(제1000조제2항), 대습상속은 다루지 않는다.
 *
 * <p>혼자 실행하지 않는다. {@code InheritanceDemo} 에서 쓴다({@code ./gradlew -q inheritance}).
 */
public final class InheritanceShare {

    /** 상속인. relation은 배우자, 직계비속, 직계존속, 형제자매 가운데 하나이고, renounced는 상속 포기 여부다. */
    public record Heir(String key, String relation, boolean renounced) {}

    /** 상속분을 나타내는 분수. 원 단위 금액은 DB의 v_heir_share 뷰에서 계산한다. */
    public record Fraction(long num, long den) {
        @Override
        public String toString() {
            return num + "/" + den;
        }
    }

    private InheritanceShare() {}

    /** 상속인별 상속분을 돌려준다. 포기했거나 순위에 들지 못한 상속인의 상속분은 0/1이다. */
    public static Map<String, Fraction> compute(List<Heir> heirs) {
        // 상속 포기는 상속이 개시된 때로 소급해 효력이 있으므로, 포기한 사람은 빼고 계산한다(민법 제1042조)
        List<Heir> active = heirs.stream().filter(h -> !h.renounced()).toList();
        boolean hasSpouse = active.stream().anyMatch(h -> h.relation().equals("배우자"));

        // 직계비속, 직계존속, 형제자매 순서로 앞 순위가 있으면 뒤 순위는 상속인이 되지 않는다(제1000조제1항)
        String blood = null;
        for (String rank : List.of("직계비속", "직계존속", "형제자매")) {
            if (active.stream().anyMatch(h -> h.relation().equals(rank))) {
                blood = rank;
                break;
            }
        }
        // 배우자는 직계비속이나 직계존속이 없으면 단독상속인이 된다(제1003조제1항)
        if (hasSpouse && "형제자매".equals(blood)) {
            blood = null;
        }

        // 같은 순위는 균분하고, 배우자는 5할을 가산한다(제1009조). 혈족 2, 배우자 3의 비율로 나눈다
        Map<String, Long> weight = new LinkedHashMap<>();
        for (Heir h : heirs) {
            // 배우자만 상속인이면 1, 혈족과 함께 상속하면 3을 준다. 순위에 들지 못한 혈족과 포기한 사람은 0이다
            long w = 0;
            if (!h.renounced()) {
                if (h.relation().equals("배우자")) {
                    w = blood == null ? 1 : 3;
                } else if (h.relation().equals(blood)) {
                    w = 2;
                }
            }
            weight.put(h.key(), w);
        }
        long total = weight.values().stream().mapToLong(Long::longValue).sum();

        // 가중치를 합계로 나눈 분수를 최대공약수로 약분한다
        Map<String, Fraction> result = new LinkedHashMap<>();
        weight.forEach((key, w) -> {
            long g = gcd(w, total);
            result.put(key, w == 0 ? new Fraction(0, 1) : new Fraction(w / g, total / g));
        });
        return result;
    }

    private static long gcd(long a, long b) {
        return b == 0 ? a : gcd(b, a % b);
    }
}
