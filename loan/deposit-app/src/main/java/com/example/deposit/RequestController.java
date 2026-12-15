package com.example.deposit;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** 결과 확인과 보상 거래 API. */
@RestController
public class RequestController {

    public record CancelRequest(String refNo) {
    }

    private final RequestLog requests;
    private final AccountService accounts;

    public RequestController(RequestLog requests, AccountService accounts) {
        this.requests = requests;
        this.accounts = accounts;
    }

    /** 결과 확인. 참조 번호로 처리한 요청과 결과를 돌려준다. 처리한 적이 없으면 빈 목록이다. */
    @GetMapping("/requests/{refNo}")
    public List<RequestLog.Entry> find(@PathVariable String refNo) {
        return requests.findAll(refNo);
    }

    @PostMapping("/transactions/{txId}/cancel")
    public AccountService.TxResult cancel(@PathVariable long txId, @RequestBody CancelRequest req) {
        return accounts.cancel(txId, req.refNo());
    }
}
