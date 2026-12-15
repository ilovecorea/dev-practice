package com.example.demo.settlement;

import java.time.LocalDate;

// 정산 테이블(settlement)에 쓰는 한 건. 수수료(fee)는 금액의 3%다.
public record Settlement(String orderId, String customerId, long amount, long fee, LocalDate settleDate) {
}
