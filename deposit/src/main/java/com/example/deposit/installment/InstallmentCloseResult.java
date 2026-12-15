package com.example.deposit.installment;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 정기적금 해지 결과.
 * lines 는 회차별 이자 계산 내역이고, contractInterest 는 약정일에 입금했을 때의 이자(계약금액 - 원금)다.
 */
public record InstallmentCloseResult(String closeType, List<Line> lines, long principal, long contractInterest,
                                     long actualInterest, long afterInterest, long interest, long payAmount) {

    /** 저축금 하나의 이자 계산 내역. to 는 빼고 계산한다. */
    public record Line(int roundNo, LocalDate from, LocalDate to, long days, BigDecimal rate, BigDecimal exact) {
    }
}
