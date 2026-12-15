package com.example.shop.infra;

import com.example.shop.order.Order;
import com.example.shop.order.OrderRepository;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcOrderRepository implements OrderRepository {

    private final JdbcClient jdbc;

    public JdbcOrderRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Order> findById(long id) {
        return jdbc.sql("select id, item, quantity from orders where id = ?")
                .param(id)
                .query(Order.class)
                .optional();
    }
}
