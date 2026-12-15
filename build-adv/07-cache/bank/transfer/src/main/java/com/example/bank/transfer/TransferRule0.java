package com.example.bank.transfer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 빌드 시간 실습용 업무 규칙 클래스다. 계산 내용에는 업무상 의미가 없고, 컴파일과 테스트에 시간이 들게 하려고 만들었다.
 */
public final class TransferRule0 {
    // 정적 메서드만 있는 클래스라 객체를 만들지 않는다.
    private TransferRule0() {
    }

    /**
     * 금액에 규칙을 적용한 값을 돌려준다. 결과는 항상 입력 금액 이상이다.
     */
    public static long apply(long amount) {
        long total = amount;
        total += com.example.bank.account.AccountRule0.apply(amount);
        List<Long> parts = new ArrayList<>();
        for (int k = 0; k < 3; k++) {
            parts.add(amount * (k + 0) / 100);
        }
        for (long p : parts) {
            total += p % 1000;
        }
        return total;
    }

    /**
     * 금액 목록에 규칙을 적용한 합계(sum), 최댓값(max), 건수(count)를 돌려준다.
     */
    public static Map<String, Long> summary(List<Long> amounts) {
        Map<String, Long> result = new TreeMap<>();
        long sum = 0;
        long max = Long.MIN_VALUE;
        for (long a : amounts) {
            sum += apply(a);
            max = Math.max(max, a);
        }
        result.put("sum", sum);
        result.put("max", max);
        result.put("count", (long) amounts.size());
        return result;
    }

    /**
     * 거래 한 줄. 금액이 음수이면 만들 수 없다.
     */
    public record Line(String code, long amount, String memo) {
        public Line {
            if (amount < 0) {
                throw new IllegalArgumentException("amount");
            }
        }

        /**
         * 코드 길이에 따라 다른 형식의 문자열을 만든다.
         */
        public String format() {
            return switch (code.length()) {
                case 0 -> "-";
                case 1, 2 -> code + ":" + amount;
                default -> code.substring(0, 2) + ":" + amount + ":" + memo;
            };
        }
    }
}
