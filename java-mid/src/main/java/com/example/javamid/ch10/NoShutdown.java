package com.example.javamid.ch10;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 중급 10편 "스레드 풀 종료" 절.
 * 스레드 풀은 shutdown() 을 호출하기 전까지 스레드를 유지한다. newFixedThreadPool 이 만드는 스레드는
 * 데몬 스레드가 아니라서, main 메서드가 끝나도 JVM이 종료되지 않는다.
 *
 * 이 예제는 두 줄("main 메서드 끝", "작업 완료")을 출력한 뒤에도 끝나지 않는다. Ctrl+C 로 종료한다.
 * 끝나지 않는 프로그램이라 테스트에는 넣지 않았다(기대 출력 파일이 없다).
 */
public class NoShutdown {
    public static void main(String[] args) {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        pool.submit(() -> System.out.println("작업 완료"));
        System.out.println("main 메서드 끝");
    }
}
