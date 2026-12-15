package com.example.deposit;

import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 실습용 장애 주입 API. 운영 코드에는 두지 않는다. */
@RestController
public class FaultController {

    private final FaultInjection fault;

    public FaultController(FaultInjection fault) {
        this.fault = fault;
    }

    @PostMapping("/test/delay")
    public Map<String, Long> delay(@RequestParam long ms) {
        fault.setDelayMs(ms);
        return Map.of("delayMs", fault.delayMs());
    }
}
