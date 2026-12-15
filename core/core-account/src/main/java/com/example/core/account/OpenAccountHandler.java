package com.example.core.account;

import com.example.core.common.TxContext;
import com.example.core.common.TxHandler;
import java.util.Map;
import org.springframework.stereotype.Component;

/** AC0001 계좌 개설. */
@Component
public class OpenAccountHandler implements TxHandler {

    private final AccountService accountService;

    public OpenAccountHandler(AccountService accountService) {
        this.accountService = accountService;
    }

    @Override
    public String txCode() {
        return "AC0001";
    }

    @Override
    public Object handle(TxContext tx, Map<String, Object> body) {
        return accountService.open(tx, (String) body.get("branch"), (String) body.get("product"),
                (String) body.get("holderName"));
    }
}
