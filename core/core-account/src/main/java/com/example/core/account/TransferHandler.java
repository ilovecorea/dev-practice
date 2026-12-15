package com.example.core.account;

import com.example.core.common.TxContext;
import com.example.core.common.TxHandler;
import java.util.Map;
import org.springframework.stereotype.Component;

/** AC3001 계좌이체(같은 은행 안). */
@Component
public class TransferHandler implements TxHandler {

    private final AccountService accountService;

    public TransferHandler(AccountService accountService) {
        this.accountService = accountService;
    }

    @Override
    public String txCode() {
        return "AC3001";
    }

    @Override
    public Object handle(TxContext tx, Map<String, Object> body) {
        return accountService.transfer(tx, (String) body.get("fromAccountNo"), (String) body.get("toAccountNo"),
                ((Number) body.get("amount")).longValue(), (String) body.get("memo"));
    }
}
