package com.example.trouble;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProductController {
    private static final Logger log = LoggerFactory.getLogger(ProductController.class);
    private final PriceClient priceClient;

    public ProductController(PriceClient priceClient) {
        this.priceClient = priceClient;
    }

    @GetMapping("/api/products/{id}")
    public Map<String, Object> product(@PathVariable long id) throws InterruptedException {
        long start = System.currentTimeMillis();
        long price = priceClient.fetchPrice(id);
        log.info("product id={} elapsed={}ms", id, System.currentTimeMillis() - start);
        return Map.of("id", id, "price", price);
    }
}
