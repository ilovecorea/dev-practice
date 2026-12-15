package com.example.loanapp;

import java.util.List;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/** 아웃박스 전달 API. 운영에서는 스케줄러가 주기적으로 실행한다. 실습에서는 실행 시점을 보려고 직접 호출한다. */
@RestController
public class OutboxController {

    private final OutboxService outbox;

    public OutboxController(OutboxService outbox) {
        this.outbox = outbox;
    }

    @PostMapping("/outbox/relay")
    public List<OutboxService.Sent> relay() {
        return outbox.relay();
    }
}
