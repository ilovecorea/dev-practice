package com.example.javamid.ch12;

/**
 * 중급 12편 "가상 스레드 만들기" 절. 가상 스레드는 LTS 버전 기준으로 Java 21부터 쓸 수 있다(JEP 444).
 * 가상 스레드도 Thread 객체라서 Thread.ofVirtual() 빌더로 만든 뒤 기존 스레드와 같은 방법으로 다룬다.
 *  - 가상 스레드를 출력하면 "VirtualThread[#번호,이름]/상태@캐리어 스레드" 꼴이다.
 *    ForkJoinPool-1-worker-1 은 이 가상 스레드를 실행한 캐리어 스레드(플랫폼 스레드)다.
 *  - 가상 스레드는 항상 데몬 스레드다.
 * 스레드 번호, 캐리어 스레드 이름, 스레드 그룹 이름은 실행할 때마다 달라서 테스트는 줄의 모양만 확인한다.
 * Java 17에서는 컴파일되지 않는다(versions/ch12/Hello).
 */
public class Hello {
    public static void main(String[] args) throws InterruptedException {
        Thread vt = Thread.ofVirtual().name("vt-1").start(() ->
                System.out.println("가상 스레드: " + Thread.currentThread()));
        vt.join();

        Thread pt = Thread.ofPlatform().name("pt-1").start(() ->
                System.out.println("플랫폼 스레드: " + Thread.currentThread()));
        pt.join();

        System.out.println("isVirtual: " + vt.isVirtual() + ", " + pt.isVirtual());
        System.out.println("isDaemon: " + vt.isDaemon() + ", " + pt.isDaemon());
    }
}
