package com.example.inner.core;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** 거래 코드를 보고 처리 메서드를 고른다. 오류는 모두 응답 코드로 바꿔 돌려준다. */
@Service
public class TxService {

    private static final Logger log = LoggerFactory.getLogger(TxService.class);

    private final AccountService accounts;
    private final InquiryService inquiry;

    public TxService(AccountService accounts, InquiryService inquiry) {
        this.accounts = accounts;
        this.inquiry = inquiry;
    }

    public TxResponse process(TxRequest request) {
        TxHeader h = request.header();
        Map<String, Object> body = request.body() == null ? Map.of() : request.body();
        long start = System.nanoTime();
        TxResponse res;
        try {
            if (h == null || blank(h.txCode()) || blank(h.channel()) || blank(h.guid())) {
                throw new BizException(ErrorCode.E001, "헤더");
            }
            res = switch (h.txCode()) {
                case "BAL01" -> TxResponse.ok(h, inquiry.balance(text(body, "acctNo"), bool(body, "fresh")));
                case "HIS01" -> TxResponse.ok(h, inquiry.history(text(body, "acctNo"), number(body, "count", 5)));
                case "TRF01" -> TxResponse.ok(h, accounts.transfer(h, text(body, "fromAcct"), text(body, "toAcct"),
                        number(body, "amount", -1), body.get("memo") == null ? null : body.get("memo").toString()));
                default -> throw new BizException(ErrorCode.E002, h.txCode());
            };
        } catch (BizException e) {
            res = TxResponse.error(h, e.code(), e.detail());
        }
        log.info("TX guid={} ch={} tx={} result={} {}ms", h == null ? "-" : h.guid(), h == null ? "-" : h.channel(),
                h == null ? "-" : h.txCode(), res.resultCode(), (System.nanoTime() - start) / 1_000_000);
        return res;
    }

    private static boolean blank(String s) {
        return s == null || s.isBlank();
    }

    private static String text(Map<String, Object> body, String key) {
        Object v = body.get(key);
        if (v == null || v.toString().isBlank()) {
            throw new BizException(ErrorCode.E001, key);
        }
        return v.toString();
    }

    private static boolean bool(Map<String, Object> body, String key) {
        return Boolean.parseBoolean(String.valueOf(body.get(key)));
    }

    private static long number(Map<String, Object> body, String key, long dflt) {
        Object v = body.get(key);
        if (v == null) {
            if (dflt < 0) {
                throw new BizException(ErrorCode.E001, key);
            }
            return dflt;
        }
        try {
            return Long.parseLong(v.toString());
        } catch (NumberFormatException e) {
            throw new BizException(ErrorCode.E001, key);
        }
    }
}
