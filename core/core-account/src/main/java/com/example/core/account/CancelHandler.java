package com.example.core.account;

import com.example.core.common.TxContext;
import com.example.core.common.TxGuidStore;
import com.example.core.common.TxHandler;
import java.util.Map;
import org.springframework.stereotype.Component;

/** AC9002 망 취소: 결과를 모르는 원거래를 취소한다. */
@Component
public class CancelHandler implements TxHandler {

    private final AccountService accountService;
    private final TxGuidStore guidStore;

    public CancelHandler(AccountService accountService, TxGuidStore guidStore) {
        this.accountService = accountService;
        this.guidStore = guidStore;
    }

    @Override
    public String txCode() {
        return "AC9002";
    }

    @Override
    public Object handle(TxContext tx, Map<String, Object> body) {
        String orgGuid = (String) body.get("orgGuid");
        String orgTxCode = (String) body.get("orgTxCode");
        // 원거래가 아직 도착하지 않았으면, 번호를 취소 상태로 먼저 기록하고 끝낸다.
        if (guidStore.claimCancelled(orgGuid, orgTxCode)) {
            return Map.of("orgGuid", orgGuid, "cancel", "NOT_ARRIVED");
        }
        TxGuidStore.Done done = guidStore.find(orgGuid).orElseThrow();
        if ("CNCL".equals(done.resultCode())) {
            return Map.of("orgGuid", orgGuid, "cancel", "ALREADY_CANCELLED");
        }
        int rows = accountService.reverse(tx, orgGuid);
        guidStore.markCancelled(orgGuid);
        return Map.of("orgGuid", orgGuid, "cancel", "REVERSED", "reversedRows", rows);
    }
}
