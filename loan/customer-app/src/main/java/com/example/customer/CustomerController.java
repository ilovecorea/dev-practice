package com.example.customer;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientException;

/** 공통 고객 원장 API. */
@RestController
public class CustomerController {

    public record MergeRequest(String fromNo, String toNo, String reason) {
    }

    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    @PostMapping("/customers/load")
    public CustomerService.LoadResult load() {
        return service.load();
    }

    @GetMapping("/customers/{customerNo}")
    public Customer find(@PathVariable String customerNo) {
        return service.find(customerNo);
    }

    @PostMapping("/customer-merges")
    public CustomerService.MergeResult merge(@RequestBody MergeRequest req) {
        return service.merge(req.fromNo(), req.toNo(), req.reason());
    }

    @ExceptionHandler(CustomerException.class)
    public ResponseEntity<Map<String, String>> handle(CustomerException e) {
        HttpStatus status = e.code().endsWith("_NOT_FOUND") ? HttpStatus.NOT_FOUND : HttpStatus.CONFLICT;
        return ResponseEntity.status(status).body(Map.of("code", e.code(), "message", e.getMessage()));
    }

    @ExceptionHandler(RestClientException.class)
    public ResponseEntity<Map<String, String>> handle(RestClientException e) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("message", "병합 반영 실패: " + e.getMostSpecificCause()));
    }
}
