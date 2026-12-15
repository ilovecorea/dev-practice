package com.example.deposit.channel;

import com.example.deposit.transaction.DepositService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** 입금 요청을 받는다. */
@RestController
public class DepositController {

    private final DepositService depositService;

    public DepositController(DepositService depositService) {
        this.depositService = depositService;
    }

    @PostMapping("/accounts/{accountNo}/deposit")
    public DepositResponse deposit(@PathVariable String accountNo, @RequestBody DepositRequest request) {
        return new DepositResponse(depositService.deposit(accountNo, request.amount()));
    }

    public record DepositRequest(long amount) {
    }

    public record DepositResponse(long balance) {
    }
}
