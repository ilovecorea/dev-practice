package com.example.core.account;

import com.example.core.common.BizException;
import com.example.core.common.ErrorCode;
import java.util.regex.Pattern;

/**
 * 계좌번호: 지점 3자리-상품 2자리-일련번호 6자리-검증 숫자 1자리.
 * 검증 숫자는 신용카드 번호 검증에 쓰는 Luhn 방식으로 붙인다.
 */
public final class AccountNo {

    private static final Pattern FORMAT = Pattern.compile("\\d{3}-\\d{2}-\\d{6}-\\d");

    private AccountNo() {
    }

    /** 지점, 상품, 일련번호로 검증 숫자를 붙인 계좌번호를 만든다. */
    public static String of(String branch, String product, long serial) {
        String body = branch + product + String.format("%06d", serial);
        return "%s-%s-%06d-%d".formatted(branch, product, serial, checkDigit(body));
    }

    /** 검증 숫자가 있는 형식이면 검증 숫자가 맞는지 확인한다. 1편의 시험용 계좌(검증 숫자 없는 형식)는 확인하지 않는다. */
    public static void validate(String accountNo) {
        if (accountNo == null || !accountNo.matches("\\d{3}-\\d{2}-\\d{6}(-\\d)?")) {
            throw new BizException(ErrorCode.A005, accountNo);
        }
        if (!FORMAT.matcher(accountNo).matches()) {
            return;
        }
        String digits = accountNo.replace("-", "");
        int expected = checkDigit(digits.substring(0, digits.length() - 1));
        if (digits.charAt(digits.length() - 1) - '0' != expected) {
            throw new BizException(ErrorCode.A006, accountNo);
        }
    }

    /** Luhn: 오른쪽 끝 숫자부터 한 칸 건너 두 배로 더하고, 합계를 10의 배수로 만드는 숫자. */
    static int checkDigit(String body) {
        int sum = 0;
        boolean twice = true;
        for (int i = body.length() - 1; i >= 0; i--) {
            int d = body.charAt(i) - '0';
            if (twice) {
                d *= 2;
                if (d > 9) {
                    d -= 9;
                }
            }
            sum += d;
            twice = !twice;
        }
        return (10 - sum % 10) % 10;
    }
}
