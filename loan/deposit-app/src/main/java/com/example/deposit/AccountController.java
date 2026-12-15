package com.example.deposit;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 여신 시스템과 실습자가 부르는 수신 API. */
@RestController
@RequestMapping("/accounts")
public class AccountController {

    public record OpenRequest(String customerNo, String productType, long amount) {
    }

    public record AmountRequest(long amount, String refNo) {
    }

    public record WithdrawRequest(long amount, boolean partialAllowed, Long holdId, String refNo) {
    }

    public record CloseRequest(Long pledgeId, Long holdId, String refNo) {
    }

    public record PledgeRequest(String loanNo, long amount) {
    }

    private final AccountService service;
    private final PledgeService pledges;
    private final FaultInjection fault;

    public AccountController(AccountService service, PledgeService pledges, FaultInjection fault) {
        this.service = service;
        this.pledges = pledges;
        this.fault = fault;
    }

    @PostMapping
    public Account open(@RequestBody OpenRequest req) {
        return service.open(req.customerNo(), req.productType(), req.amount());
    }

    @GetMapping("/{accountNo}")
    public Account find(@PathVariable String accountNo) {
        return service.find(accountNo)
                .orElseThrow(() -> new AccountException("ACCOUNT_NOT_FOUND", "계좌 없음: " + accountNo));
    }

    @PostMapping("/{accountNo}/deposits")
    public AccountService.TxResult deposit(@PathVariable String accountNo, @RequestBody AmountRequest req) {
        return service.deposit(accountNo, req.amount(), req.refNo());
    }

    @PostMapping("/{accountNo}/withdrawals")
    public AccountService.TxResult withdraw(@PathVariable String accountNo, @RequestBody WithdrawRequest req) {
        AccountService.TxResult result = service.withdraw(accountNo, req.amount(), req.partialAllowed(), req.holdId(), req.refNo());
        fault.pause(); // 출금을 커밋한 뒤 응답만 늦춘다
        return result;
    }

    @PostMapping("/{accountNo}/close")
    public AccountService.CloseResult close(@PathVariable String accountNo, @RequestBody CloseRequest req) {
        AccountService.CloseResult result = service.close(accountNo, req.pledgeId(), req.holdId(), req.refNo());
        fault.pause(); // 해지를 커밋한 뒤 응답만 늦춘다
        return result;
    }

    @PostMapping("/{accountNo}/pledges")
    public Pledge pledge(@PathVariable String accountNo, @RequestBody PledgeRequest req) {
        return pledges.create(accountNo, req.loanNo(), req.amount());
    }
}
