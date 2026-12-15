package com.example.ops;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class PaymentController {

    private final PaymentProperties properties;

    PaymentController(PaymentProperties properties) {
        this.properties = properties;
    }

    @GetMapping("/payment/key-length")
    int keyLength() {
        return properties.apiKey().length();
    }
}
