package com.example.deposit;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** 고객 원장이 부르는 고객 번호 병합 API. */
@RestController
public class CustomerMergeController {

    public record MergeRequest(String toNo, long mergeId) {
    }

    private final CustomerMergeService service;

    public CustomerMergeController(CustomerMergeService service) {
        this.service = service;
    }

    @PostMapping("/customers/{customerNo}/merge")
    public CustomerMergeService.MergeResult merge(@PathVariable String customerNo, @RequestBody MergeRequest req) {
        return service.merge(customerNo, req.toNo(), req.mergeId());
    }
}
