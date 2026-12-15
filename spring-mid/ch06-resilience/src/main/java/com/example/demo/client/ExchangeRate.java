package com.example.demo.client;

import java.math.BigDecimal;
import java.time.LocalDate;

// Jackson 이 JSON 의 baseDate 문자열을 LocalDate 로 바꿔 넣는다.
public record ExchangeRate(String currency, BigDecimal rate, LocalDate baseDate) {
}
