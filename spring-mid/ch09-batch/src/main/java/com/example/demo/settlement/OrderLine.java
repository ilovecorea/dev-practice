package com.example.demo.settlement;

// 입력 파일(orderId,customerId,amount)의 한 줄.
public record OrderLine(String orderId, String customerId, long amount) {
}
