package com.example.fw;

import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 모든 거래를 /tx.do 하나로 받아 거래 코드로 나눠 보낸다. */
@RestController
public class TxController {

    private final TxDispatcher txDispatcher;

    public TxController(TxDispatcher txDispatcher) {
        this.txDispatcher = txDispatcher;
    }

    @PostMapping(value = "/tx.do")
    public Map<String, Object> handle(@RequestParam Map<String, String> in) {
        Map<String, Object> out = new HashMap<>(txDispatcher.dispatch(in.get("txCode"), in));
        out.put("rspCd", "0000");
        return out;
    }
}
