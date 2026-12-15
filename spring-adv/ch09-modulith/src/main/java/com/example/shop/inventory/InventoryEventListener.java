package com.example.shop.inventory;

import com.example.shop.inventory.internal.StockStore;
import com.example.shop.order.OrderPlaced;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
class InventoryEventListener {

    private final StockStore stock;

    InventoryEventListener(StockStore stock) {
        this.stock = stock;
    }

    @ApplicationModuleListener
    void on(OrderPlaced event) {
        if (stock.decrease(event.item(), event.quantity()) == 0) {
            throw new IllegalStateException("재고가 부족합니다: " + event.item());
        }
    }
}
