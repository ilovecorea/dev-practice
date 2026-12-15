package com.example.deposit.account;

/** 계좌번호 = 상품 코드 3자리 + 일련번호 7자리 + 검증 숫자 1자리 */
public final class AccountNumber {

    private AccountNumber() {
    }

    public static String create(String productCode, long serial) {
        if (serial < 1 || serial > 9_999_999) {
            throw new IllegalArgumentException("일련번호 범위를 벗어났습니다: " + serial);
        }
        String body = productCode + String.format("%07d", serial);
        return body + checkDigit(body);
    }

    public static boolean isValid(String accountNo) {
        if (accountNo == null || !accountNo.matches("\\d{11}")) {
            return false;
        }
        return checkDigit(accountNo.substring(0, 10)) == accountNo.charAt(10) - '0';
    }

    /** Luhn 알고리즘: 검증 숫자 바로 왼쪽 자리부터 한 자리 걸러 두 배로 해서 모두 더한다. */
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
