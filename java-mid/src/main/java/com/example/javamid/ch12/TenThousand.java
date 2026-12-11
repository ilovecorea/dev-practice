package com.example.javamid.ch12;

import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

/**
 * 중급 12편 "작업 1만 건 처리 비교" 절.
 * 1초씩 기다리는 작업을 세 가지 실행기 가운데 하나에 맡긴다.
 *  - pool: 스레드 200개짜리 고정 스레드 풀. 1만 건이면 200건씩 50번에 나눠 처리해 50초쯤 걸린다.
 *  - platform: 작업마다 플랫폼 스레드를 새로 만든다. macOS에서는 프로세스 하나의 스레드 수 상한(8192개)에
 *    걸려 1만 건을 다 만들지 못하고 OutOfMemoryError 로 끝난다.
 *  - virtual: 작업마다 가상 스레드를 새로 만든다. 1만 건이 1초쯤에 끝난다.
 *
 * <pre>
 *   ./gradlew -q run -Pexample=ch12.TenThousand --args="pool 10000"
 *   ./gradlew -q run -Pexample=ch12.TenThousand --args="virtual 100000"
 * </pre>
 * 글의 코드는 인자 두 개가 꼭 있어야 한다. 여기서는 인자가 없으면 virtual 10000 으로 실행한다.
 * pool 과 platform 은 오래 걸리거나 오류로 끝나므로 테스트에서는 virtual 만 실행하고, 걸린 시간은 모양만 확인한다.
 */
public class TenThousand {
    public static void main(String[] args) {
        String mode = args.length > 0 ? args[0] : "virtual";
        int tasks = args.length > 1 ? Integer.parseInt(args[1]) : 10_000;
        long start = System.nanoTime();
        try (ExecutorService executor = switch (mode) {
            case "pool" -> Executors.newFixedThreadPool(200);
            case "platform" -> Executors.newThreadPerTaskExecutor(Thread.ofPlatform().factory());
            default -> Executors.newVirtualThreadPerTaskExecutor();
        }) {
            IntStream.range(0, tasks).forEach(i -> executor.submit(() -> {
                Thread.sleep(Duration.ofSeconds(1));
                return i;
            }));
        }
        System.out.printf("%s: 1초 작업 %d건 %.1f초%n", mode, tasks, (System.nanoTime() - start) / 1e9);
    }
}
