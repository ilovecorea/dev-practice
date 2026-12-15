package com.example.shop.inventory;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.shop.inventory.internal.StockStore;
import com.example.shop.order.OrderPlaced;
import org.junit.jupiter.api.Test;
import com.example.shop.order.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.Scenario;

@ApplicationModuleTest
class InventoryModuleTests {

    @Autowired
    StockStore stock;

    @Autowired
    ApplicationContext context;

    @Test
    void orderModuleIsNotLoaded() {
        assertThat(context.getBeanNamesForType(OrderService.class)).isEmpty();
    }

    @Test
    void decreasesStockWhenOrderPlaced(Scenario scenario) {
        int before = stock.quantity("키보드");

        scenario.publish(new OrderPlaced(100, "키보드", 1))
                .andWaitForStateChange(() -> stock.quantity("키보드"), q -> q < before)
                .andVerify(q -> assertThat(q).isEqualTo(before - 1));
    }
}
