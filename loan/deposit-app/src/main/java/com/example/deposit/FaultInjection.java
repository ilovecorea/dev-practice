package com.example.deposit;

import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Component;

/** 실습용 장애 주입. 지정한 시간만큼 응답을 늦춘다. 처리는 이미 커밋된 뒤라 여신 시스템만 응답을 기다리다 끊는다. */
@Component
public class FaultInjection {

    private final AtomicLong delayMs = new AtomicLong();

    public void setDelayMs(long ms) {
        delayMs.set(ms);
    }

    public long delayMs() {
        return delayMs.get();
    }

    public void pause() {
        long ms = delayMs.get();
        if (ms <= 0) {
            return;
        }
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
