package com.example.trouble;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// 장애를 일부러 만드는 실습용 스위치. 운영 코드에는 넣지 않는다.
@RestController
public class FaultController {
    private static final Logger log = LoggerFactory.getLogger(FaultController.class);
    private final PriceClient priceClient;

    public FaultController(PriceClient priceClient) {
        this.priceClient = priceClient;
    }

    @PostMapping("/fault/delay")
    public Map<String, Object> delay(@RequestParam long ms) {
        priceClient.setDelayMs(ms);
        log.warn("fault: price delay set to {}ms", ms);
        return Map.of("delayMs", ms);
    }
}
