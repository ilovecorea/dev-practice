package com.example.shop.inventory.internal;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
public class StockStore {

    private final JdbcClient jdbc;

    public StockStore(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public int decrease(String item, int quantity) {
        return jdbc.sql("update stock set quantity = quantity - ? where item = ? and quantity >= ?")
                .params(quantity, item, quantity)
                .update();
    }

    public int quantity(String item) {
        return jdbc.sql("select quantity from stock where item = ?")
                .param(item)
                .query(Integer.class)
                .single();
    }
}
