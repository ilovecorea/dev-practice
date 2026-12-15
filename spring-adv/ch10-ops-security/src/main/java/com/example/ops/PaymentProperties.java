package com.example.ops;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.payment")
public record PaymentProperties(String url, String apiKey) {
}
