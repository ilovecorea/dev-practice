package com.example.deposit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

/** 공통 고객 원장에서 고객 상태를 읽는다. */
@Component
public class CustomerClient {

    record Customer(String customerNo, String status, String mergedInto) {
    }

    private final RestClient client;

    public CustomerClient(RestClient.Builder builder, @Value("${customer.base-url}") String baseUrl) {
        this.client = builder.baseUrl(baseUrl).build();
    }

    /** 원장에 없거나 병합된 고객 번호면 거절한다. */
    public void requireActive(String customerNo) {
        Customer c;
        try {
            c = client.get().uri("/customers/{no}", customerNo).retrieve().body(Customer.class);
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new AccountException("CUSTOMER_NOT_FOUND", "고객 원장에 없는 고객: " + customerNo);
            }
            throw e;
        }
        if ("MERGED".equals(c.status())) {
            throw new AccountException("CUSTOMER_MERGED", "병합된 고객 번호: " + customerNo + ", 사용할 번호 " + c.mergedInto());
        }
    }
}
