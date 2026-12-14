package com.example.trouble;

import java.util.Map;
import java.util.concurrent.Semaphore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class QuoteController {
    private static final Logger log = LoggerFactory.getLogger(QuoteController.class);
    private final RemotePriceClient remotePriceClient;
    // 보고서는 동시에 2건까지만 만든다. 나머지 요청은 허가를 기다린다.
    private final Semaphore reportPermits = new Semaphore(2);

    public QuoteController(RemotePriceClient remotePriceClient) {
        this.remotePriceClient = remotePriceClient;
    }

    @GetMapping("/api/quotes/{id}")
    public Map<String, Object> quote(@PathVariable long id,
                                     @RequestParam(defaultValue = "default") String client,
                                     @RequestParam(defaultValue = "GET") String method) {
        long start = System.currentTimeMillis();
        String price = remotePriceClient.fetch(id, client, method);
        log.info("quote id={} client={} elapsed={}ms", id, client, System.currentTimeMillis() - start);
        return Map.of("id", id, "price", price);
    }

    @GetMapping("/api/reports/{id}")
    public Map<String, Object> report(@PathVariable long id) throws InterruptedException {
        reportPermits.acquire();
        try {
            Thread.sleep(10_000); // 보고서 생성에 10초가 걸린다고 가정한다
            return Map.of("id", id, "status", "done");
        } finally {
            reportPermits.release();
        }
    }
}
