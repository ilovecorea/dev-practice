package com.example.inner.core;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** 모든 거래를 POST /tx 하나로 받는다. 어떤 거래인지는 헤더의 거래 코드로 정한다. */
@RestController
public class TxController {

    private final TxService service;

    public TxController(TxService service) {
        this.service = service;
    }

    @PostMapping("/tx")
    public TxResponse tx(@RequestBody TxRequest request) {
        return service.process(request);
    }
}
