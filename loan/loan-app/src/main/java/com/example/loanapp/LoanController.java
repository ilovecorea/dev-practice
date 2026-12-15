package com.example.loanapp;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

/** 자동이체 계좌 등록과 자동이체 실행 API. */
@RestController
public class LoanController {

    public record RepayAccountRequest(String accountNo) {
    }

    private final RepayAccountService repayAccount;
    private final AutoTransferService autoTransfer;
    private final SecuredLoanService securedLoan;
    private final CollateralService collateral;
    private final PayoffCalculator payoff;
    private final AccelerationService acceleration;
    private final SetoffService setoff;
    private final CustomerMergeService customerMerge;

    public record MergeRequest(String toNo, long mergeId) {
    }

    public LoanController(RepayAccountService repayAccount, AutoTransferService autoTransfer,
                          SecuredLoanService securedLoan, CollateralService collateral, PayoffCalculator payoff,
                          AccelerationService acceleration, SetoffService setoff, CustomerMergeService customerMerge) {
        this.repayAccount = repayAccount;
        this.autoTransfer = autoTransfer;
        this.securedLoan = securedLoan;
        this.collateral = collateral;
        this.payoff = payoff;
        this.acceleration = acceleration;
        this.setoff = setoff;
        this.customerMerge = customerMerge;
    }

    @PutMapping("/loans/{loanNo}/repay-account")
    public Map<String, String> register(@PathVariable String loanNo, @RequestBody RepayAccountRequest req) {
        repayAccount.register(loanNo, req.accountNo());
        return Map.of("loanNo", loanNo, "repayAccountNo", req.accountNo());
    }

    @PostMapping("/auto-transfers")
    public List<AutoTransferService.Result> run(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) String loanNo) {
        return autoTransfer.run(date, loanNo);
    }

    @PostMapping("/secured-loans")
    public SecuredLoanService.Opened openSecured(@RequestBody SecuredLoanService.OpenRequest req) {
        return securedLoan.open(req);
    }

    @PostMapping("/loans/{loanNo}/collateral-repayment")
    public CollateralService.CollateralRepayment repayWithCollateral(@PathVariable String loanNo,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return collateral.repayWithCollateral(loanNo, date);
    }

    @GetMapping("/loans/{loanNo}/payoff")
    public Payoff payoff(@PathVariable String loanNo,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return payoff.calculate(loanNo, date);
    }

    @PostMapping("/loans/{loanNo}/acceleration-notice")
    public AccelerationService.Notice accelerationNotice(@PathVariable String loanNo,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return acceleration.notice(loanNo, date);
    }

    @PostMapping("/loans/{loanNo}/acceleration")
    public AccelerationService.Accelerated accelerate(@PathVariable String loanNo,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return acceleration.accelerate(loanNo, date);
    }

    @PostMapping("/loans/{loanNo}/setoff-notice")
    public SetoffService.NoticeResult setoffNotice(@PathVariable String loanNo,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return setoff.notice(loanNo, date);
    }

    @PostMapping("/loans/{loanNo}/setoff")
    public SetoffService.SetoffResult setoff(@PathVariable String loanNo,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate arrivalDate) {
        return setoff.execute(loanNo, arrivalDate);
    }

    @PostMapping("/customers/{customerNo}/merge")
    public CustomerMergeService.MergeResult mergeCustomer(@PathVariable String customerNo,
                                                          @RequestBody MergeRequest req) {
        return customerMerge.merge(customerNo, req.toNo(), req.mergeId());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handle(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
    }

    /** 수신 시스템이 업무 오류(4xx)로 거절한 요청은 거절 내용을 그대로 돌려준다. */
    @ExceptionHandler(HttpClientErrorException.class)
    public ResponseEntity<Map<String, String>> handle(HttpClientErrorException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("message", "수신 시스템 거절: " + e.getResponseBodyAsString()));
    }

    @ExceptionHandler(RestClientException.class)
    public ResponseEntity<Map<String, String>> handle(RestClientException e) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("message", "수신 시스템 호출 실패: " + e.getMostSpecificCause()));
    }
}
