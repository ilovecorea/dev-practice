package com.example.core.account;

import com.example.core.common.TxContext;
import com.example.core.common.TxHandler;
import java.util.Map;
import org.springframework.stereotype.Component;

/** AC1001 잔액 조회. */
@Component
public class BalanceInquiryHandler implements TxHandler {

    private final AccountService accountService;

    public BalanceInquiryHandler(AccountService accountService) {
        this.accountService = accountService;
    }

    @Override
    public String txCode() {
        return "AC1001";
    }

    /** 조회는 다시 처리해도 잔액이 바뀌지 않으므로 거래 고유번호를 기록하지 않는다. */
    @Override
    public boolean preventDuplicate() {
        return false;
    }

    @Override
    public Object handle(TxContext tx, Map<String, Object> body) {
        return accountService.inquire(tx, (String) body.get("accountNo"));
    }
}
