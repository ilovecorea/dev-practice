package com.example.trouble;

import org.springframework.stereotype.Component;

// 외부 시스템에 가격을 묻는 클라이언트를 흉내 낸다. 응답 지연은 FaultController로 바꾼다.
@Component
public class PriceClient {
    private volatile long delayMs = 50;

    public long fetchPrice(long productId) throws InterruptedException {
        Thread.sleep(delayMs);
        return productId * 1000;
    }

    public void setDelayMs(long delayMs) { this.delayMs = delayMs; }
    public long getDelayMs() { return delayMs; }
}
