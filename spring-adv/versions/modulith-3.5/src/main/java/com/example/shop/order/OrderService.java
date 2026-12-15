package com.example.shop.order;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final JdbcClient jdbc;
    private final ApplicationEventPublisher events;

    public OrderService(JdbcClient jdbc, ApplicationEventPublisher events) {
        this.jdbc = jdbc;
        this.events = events;
    }

    @Transactional
    public long place(String item, int quantity) {
        long id = jdbc.sql("insert into orders (item, quantity) values (?, ?) returning id")
                .params(item, quantity)
                .query(Long.class)
                .single();
        events.publishEvent(new OrderPlaced(id, item, quantity));
        return id;
    }
}
