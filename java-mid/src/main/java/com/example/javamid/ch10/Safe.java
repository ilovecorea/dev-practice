package com.example.javamid.ch10;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * 중급 10편 "synchronized와 AtomicInteger로 경쟁 상태 없애기" 절.
 *  - synchronized: 같은 잠금 객체로 잠근 블록에는 한 번에 한 스레드만 들어간다. 여러 문장을 한꺼번에 보호할 때 쓴다.
 *  - AtomicInteger: incrementAndGet() 이 읽기, 더하기, 쓰기를 나눌 수 없는 하나의 연산으로 실행한다.
 *    처리 건수나 순번처럼 값 하나를 늘릴 때 쓴다.
 * 두 방법 모두 200만을 출력한다.
 */
public class Safe {
    static int syncCount = 0;
    static final Object lock = new Object();
    static final AtomicInteger atomicCount = new AtomicInteger();

    public static void main(String[] args) throws InterruptedException {
        syncCount = 0;          // 같은 JVM에서 다시 실행해도 0에서 시작하게 한다(글에는 없는 두 줄이다).
        atomicCount.set(0);
        Runnable add = () -> {
            for (int i = 0; i < 1_000_000; i++) {
                synchronized (lock) {
                    syncCount++;
                }
                atomicCount.incrementAndGet();
            }
        };
        Thread t1 = new Thread(add);
        Thread t2 = new Thread(add);
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        System.out.println("synchronized = " + syncCount);
        System.out.println("AtomicInteger = " + atomicCount.get());
    }
}
