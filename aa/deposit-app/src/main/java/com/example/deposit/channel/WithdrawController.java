package com.example.deposit.channel;

import com.example.deposit.transaction.WithdrawService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** 출금 요청을 받는다. */
@RestController
public class WithdrawController {

    private final WithdrawService withdrawService;

    public WithdrawController(WithdrawService withdrawService) {
        this.withdrawService = withdrawService;
    }

    @PostMapping("/accounts/{accountNo}/withdraw")
    public WithdrawResponse withdraw(@PathVariable String accountNo, @RequestBody WithdrawRequest request) {
        long balance = withdrawService.withdraw(accountNo, request.amount());
        return new WithdrawResponse(balance);
    }

    public record WithdrawRequest(long amount) {
    }

    public record WithdrawResponse(long balance) {
    }
}
