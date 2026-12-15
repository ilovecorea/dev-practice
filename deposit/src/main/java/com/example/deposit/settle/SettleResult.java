package com.example.deposit.settle;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** 결산 결과. details 는 잔액과 이율이 같은 기간별 적수다. */
public record SettleResult(LocalDate from, LocalDate to, long days, long jeoksu, long interest, Long txnNo,
                           List<Detail> details) {

    /** 잔액과 이율이 같은 기간. to 는 빼고 계산한다. */
    public record Detail(LocalDate from, LocalDate to, long balance, BigDecimal rate) {
        public long days() {
            return to.toEpochDay() - from.toEpochDay();
        }

        public long jeoksu() {
            return balance * days();
        }
    }
}
