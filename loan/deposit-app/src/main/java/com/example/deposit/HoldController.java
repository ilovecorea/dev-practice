package com.example.deposit;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** 지급정지 API와 고객별 계좌 목록 API. */
@RestController
public class HoldController {

    public record HoldRequest(String reason, String refNo) {
    }

    private final HoldService holds;

    public HoldController(HoldService holds) {
        this.holds = holds;
    }

    @PostMapping("/accounts/{accountNo}/holds")
    public Hold hold(@PathVariable String accountNo, @RequestBody HoldRequest req) {
        return holds.create(accountNo, req.reason(), req.refNo());
    }

    @PostMapping("/holds/{holdId}/release")
    public Hold release(@PathVariable long holdId) {
        return holds.release(holdId);
    }

    @GetMapping("/customers/{customerNo}/accounts")
    public List<HoldService.CustomerAccount> accounts(@PathVariable String customerNo) {
        return holds.customerAccounts(customerNo);
    }
}
