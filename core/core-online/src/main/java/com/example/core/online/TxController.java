package com.example.core.online;

import com.example.core.common.TxDispatcher;
import com.example.core.common.TxRequest;
import com.example.core.common.TxResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** 모든 온라인 거래를 받는 하나의 진입점. */
@RestController
public class TxController {

    private final TxDispatcher dispatcher;

    public TxController(TxDispatcher dispatcher) {
        this.dispatcher = dispatcher;
    }

    @PostMapping("/tx")
    public TxResponse handle(@RequestBody TxRequest request) {
        return dispatcher.dispatch(request);
    }
}
