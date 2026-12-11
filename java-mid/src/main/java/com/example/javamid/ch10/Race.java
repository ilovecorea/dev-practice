package com.example.javamid.ch10;

/**
 * 중급 10편 "경쟁 상태" 절.
 * 두 스레드가 count 를 각각 100만 번씩 1 증가시킨다. 정상이라면 200만이어야 한다.
 * count++ 는 값을 읽고, 1을 더하고, 다시 쓰는 세 단계다. 두 스레드가 같은 값을 읽은 뒤 각각 쓰면
 * 두 번 더했는데도 값은 한 번만 늘어난다. 그래서 결과는 200만보다 작고 실행할 때마다 다르다.
 * 글에 실린 값은 986090, 1066809, 1073725, 1705620, 1769542 다. 테스트는 줄의 모양만 확인한다.
 */
public class Race {
    static int count = 0;

    public static void main(String[] args) throws InterruptedException {
        count = 0;   // 같은 JVM에서 다시 실행해도 0에서 시작하게 한다(글에는 없는 줄이다).
        Runnable add = () -> {
            for (int i = 0; i < 1_000_000; i++) {
                count++;
            }
        };
        Thread t1 = new Thread(add);
        Thread t2 = new Thread(add);
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        System.out.println("count = " + count);
    }
}
