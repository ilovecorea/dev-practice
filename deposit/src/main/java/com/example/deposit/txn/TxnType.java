package com.example.deposit.txn;

/** 거래 구분. code 는 txn_history.txn_type 에 저장하는 값이다. */
public enum TxnType {
    DEPOSIT("10", "입금"),
    DEPOSIT_CANCEL("11", "입금취소"),
    WITHDRAW("20", "출금"),
    WITHDRAW_CANCEL("21", "출금취소"),
    INTEREST("30", "결산이자"),
    CLOSE_INTEREST("31", "해지이자"),
    WITHHOLD("40", "원천징수");

    private final String code;
    private final String label;

    TxnType(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String code() {
        return code;
    }

    public String label() {
        return label;
    }

    /** 이 거래를 되돌리는 취소 거래 구분. 취소 거래는 다시 취소할 수 없으므로 null 이다. */
    public TxnType cancelType() {
        return switch (this) {
            case DEPOSIT -> DEPOSIT_CANCEL;
            case WITHDRAW -> WITHDRAW_CANCEL;
            default -> null;
        };
    }

    /** 잔액에 더하는 거래이면 1, 빼는 거래이면 -1. */
    public int sign() {
        return this == DEPOSIT || this == WITHDRAW_CANCEL || this == INTEREST || this == CLOSE_INTEREST ? 1 : -1;
    }

    public static TxnType of(String code) {
        for (TxnType t : values()) {
            if (t.code.equals(code)) {
                return t;
            }
        }
        throw new IllegalArgumentException("알 수 없는 거래 구분: " + code);
    }
}
