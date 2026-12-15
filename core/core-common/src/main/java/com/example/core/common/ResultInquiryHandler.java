package com.example.core.common;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

/** AC9001 결과 확인: 원거래의 거래 고유번호로 처리 결과를 돌려준다. */
@Component
public class ResultInquiryHandler implements TxHandler {

    private final TxGuidStore guidStore;

    public ResultInquiryHandler(TxGuidStore guidStore) {
        this.guidStore = guidStore;
    }

    @Override
    public String txCode() {
        return "AC9001";
    }

    @Override
    public boolean preventDuplicate() {
        return false;
    }

    @Override
    public Object handle(TxContext tx, Map<String, Object> body) {
        String orgGuid = (String) body.get("orgGuid");
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("orgGuid", orgGuid);
        guidStore.find(orgGuid).ifPresentOrElse(done -> {
            result.put("orgTxCode", done.txCode());
            result.put("orgResultCode", done.resultCode());
            result.put("orgBody", done.body());
        }, () -> result.put("orgResultCode", "NONE"));
        return result;
    }
}
