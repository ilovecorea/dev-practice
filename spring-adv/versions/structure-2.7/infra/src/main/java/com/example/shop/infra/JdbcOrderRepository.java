package com.example.shop.infra;

import com.example.shop.order.Order;
import com.example.shop.order.OrderRepository;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcOrderRepository implements OrderRepository {

    private final JdbcTemplate jdbc;

    public JdbcOrderRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Order> findById(long id) {
        return jdbc.query("select id, item, quantity from orders where id = ?",
                (rs, n) -> new Order(rs.getLong("id"), rs.getString("item"), rs.getInt("quantity")), id)
                .stream().findFirst();
    }
}
