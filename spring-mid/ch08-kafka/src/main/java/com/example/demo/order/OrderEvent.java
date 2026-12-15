package com.example.demo.order;

// 주문 메시지. 생산자는 이 레코드를 JSON 으로 보내고, 소비자는 JSON 을 이 레코드로 읽는다.
public record OrderEvent(String orderId, String customerId, long amount) {
}
