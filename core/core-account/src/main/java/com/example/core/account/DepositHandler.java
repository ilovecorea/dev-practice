package com.example.core.account;

import com.example.core.common.TxContext;
import com.example.core.common.TxHandler;
import java.util.Map;
import org.springframework.stereotype.Component;

/** AC2001 입금. */
@Component
public class DepositHandler implements TxHandler {

    private final AccountService accountService;

    public DepositHandler(AccountService accountService) {
        this.accountService = accountService;
    }

    @Override
    public String txCode() {
        return "AC2001";
    }

    @Override
    public Object handle(TxContext tx, Map<String, Object> body) {
        return accountService.deposit(tx, (String) body.get("accountNo"),
                ((Number) body.get("amount")).longValue(), (String) body.get("memo"));
    }
}
