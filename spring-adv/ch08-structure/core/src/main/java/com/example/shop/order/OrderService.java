package com.example.shop.order;

import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final OrderRepository repository;

    public OrderService(OrderRepository repository) {
        this.repository = repository;
    }

    public Order find(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("주문이 없습니다: " + id));
    }
}
