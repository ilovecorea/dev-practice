package com.example.javamid.ch10;

import java.time.Duration;

/**
 * 중급 10편 "Thread 빌더와 Duration 메서드" 절. LTS 버전 기준으로 Java 21부터 쓸 수 있다.
 *  - Thread.ofPlatform().name("batch-", 1): 이 빌더로 만드는 스레드 이름에 batch-1, batch-2 처럼 번호가 붙는다.
 *  - join(Duration), sleep(Duration): 대기 시간을 Duration 으로 지정한다.
 *  - threadId(): getId() 를 대신한다. 값은 실행할 때마다 달라서 테스트는 줄의 모양만 확인한다(글의 값은 25).
 * Java 17에서는 컴파일되지 않는다(versions/ch10/NewApi).
 */
public class NewApi {
    public static void main(String[] args) throws InterruptedException {
        Thread t = Thread.ofPlatform().name("batch-", 1).start(() -> System.out.println("실행: " + Thread.currentThread().getName()));
        t.join(Duration.ofSeconds(1));
        System.out.println("threadId = " + t.threadId());
        Thread.sleep(Duration.ofMillis(100));
    }
}
