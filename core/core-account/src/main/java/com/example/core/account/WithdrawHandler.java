package com.example.core.account;

import com.example.core.common.TxContext;
import com.example.core.common.TxHandler;
import java.util.Map;
import org.springframework.stereotype.Component;

/** AC2002 출금. */
@Component
public class WithdrawHandler implements TxHandler {

    private final AccountService accountService;

    public WithdrawHandler(AccountService accountService) {
        this.accountService = accountService;
    }

    @Override
    public String txCode() {
        return "AC2002";
    }

    @Override
    public Object handle(TxContext tx, Map<String, Object> body) {
        return accountService.withdraw(tx, (String) body.get("accountNo"),
                ((Number) body.get("amount")).longValue(), (String) body.get("memo"));
    }
}
