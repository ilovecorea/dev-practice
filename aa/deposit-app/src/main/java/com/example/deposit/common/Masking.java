package com.example.deposit.common;

/** 로그에 남기는 개인정보를 가린다. */
public final class Masking {

    private Masking() {
    }

    /** 계좌번호는 앞 3자리와 뒤 3자리만 남긴다. 예: 1101234567890 -> 110*******890 */
    public static String accountNo(String accountNo) {
        if (accountNo == null || accountNo.length() <= 6) {
            return "***";
        }
        return accountNo.substring(0, 3)
                + "*".repeat(accountNo.length() - 6)
                + accountNo.substring(accountNo.length() - 3);
    }
}
