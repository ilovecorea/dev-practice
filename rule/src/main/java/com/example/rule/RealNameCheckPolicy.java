package com.example.rule;

import java.sql.SQLException;
import java.time.LocalDate;

/**
 * 거래 종류와 금액으로 실명확인을 생략할 수 있는지 판정한다(금융실명법 제3조제2항, 시행령 제4조제1항).
 *
 * <p>금융 업무 규정 실습 2편 "Java로 실명확인 기록과 함께 계좌 개설하기" 절에서 쓴다. 규칙은 같은 편 "실명확인 생략 거래" 절에서 설명한다.
 *
 * <p>혼자 실행하지 않는다. {@code RealNameDemo} 에서 쓴다({@code ./gradlew -q realName}).
 */
public final class RealNameCheckPolicy {

    /** 거래 종류: 계좌 개설, 계속거래, 공과금 수납, 송금. */
    public enum TxType { OPEN_ACCOUNT, CONTINUING, UTILITY_PAYMENT, CASH_REMIT }

    /** required가 true이면 실명확인이 필요하다. reason에는 판정 근거를 적는다. */
    public record Decision(boolean required, String reason) {}

    private final RegParam param;

    public RealNameCheckPolicy(RegParam param) {
        this.param = param;
    }

    public Decision decide(TxType type, long amount, boolean verifiedAccount, LocalDate txDate) throws SQLException {
        return switch (type) {
            case OPEN_ACCOUNT -> new Decision(true, "계좌 개설은 생략 대상이 아님(법 제3조제1항)");
            case CONTINUING -> verifiedAccount
                    ? new Decision(false, "실명이 확인된 계좌의 계속거래(시행령 제4조제1항제1호)")
                    : new Decision(true, "실명이 확인되지 않은 계좌");
            case UTILITY_PAYMENT -> new Decision(false, "공과금 수납(시행령 제4조제1항제2호)");
            case CASH_REMIT -> {
                // 생략 한도는 거래일에 시행 중인 값을 reg_param에서 읽는다.
                // "이하" 기준이므로 한도와 같은 금액까지 실명확인을 생략한다
                RegParam.Value limit = param.valueAt("RN_REMIT_EXEMPT_LIMIT", txDate);
                yield amount <= limit.amount()
                        ? new Decision(false, String.format("%,d원 이하 송금(시행령 %s)", limit.amount(), limit.article()))
                        : new Decision(true, String.format("%,d원 초과 송금", limit.amount()));
            }
        };
    }
}
