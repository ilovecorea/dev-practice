package com.example.loanapp;

/** 상환 방식. 이름은 DB의 repay_method 값과 같다. */
public enum RepayMethod {
    BULLET("만기일시상환"),
    EQUAL_PRINCIPAL("원금균등분할상환"),
    EQUAL_PAYMENT("원리금균등분할상환");

    private final String label;

    RepayMethod(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
