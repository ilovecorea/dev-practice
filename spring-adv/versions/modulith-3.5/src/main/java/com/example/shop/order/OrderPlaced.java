package com.example.shop.order;

public record OrderPlaced(long orderId, String item, int quantity) {
}
