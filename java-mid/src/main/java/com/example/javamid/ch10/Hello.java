package com.example.javamid.ch10;

/**
 * 중급 10편 "스레드 만들기" 절.
 * 작업(Runnable)은 Thread 에 넘긴 뒤 start() 를 호출해야 새 스레드에서 실행된다.
 * run() 을 직접 호출하면 새 스레드를 만들지 않고, 호출한 스레드에서 그대로 실행한다.
 * t.join() 은 t 가 끝날 때까지 기다린다. 빼면 "main 종료" 가 worker-1 의 출력보다 먼저 나올 수 있다.
 *
 * 둘째 줄은 이 main 을 호출한 스레드의 이름이다. java 명령으로 실행하면 글처럼 main 이고,
 * 테스트에서 실행하면 테스트를 실행하는 스레드의 이름이 나온다. 그래서 테스트는 이 줄의 모양만 확인한다.
 */
public class Hello {
    public static void main(String[] args) throws InterruptedException {
        Runnable task = () -> System.out.println("작업 실행: " + Thread.currentThread().getName());
        Thread t = new Thread(task, "worker-1");
        t.start();
        t.join();
        task.run();
        System.out.println("main 종료");
    }
}
