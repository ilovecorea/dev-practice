package com.example.javamid.ch10;

/**
 * 중급 10편 "Thread.stop()과 suspend()" 절.
 * 5초 동안 기다리는 스레드를 stop() 으로 멈추려고 한 뒤 interrupt() 를 보낸다.
 *  - Java 17까지: stop() 이 스레드를 바로 멈춘다. "stop 호출 성공" 만 출력된다.
 *  - Java 21부터: stop() 이 UnsupportedOperationException 을 던진다. 스레드는 interrupt() 를 받은 뒤 스스로 끝난다.
 * stop() 을 호출하는 코드는 interrupt() 로 바꿔야 한다.
 *
 * stop() 은 제거 예정 API라서 이 프로젝트를 빌드하면 이 파일에서 [removal] 경고가 나온다. 예제가 일부러 낸 것이다.
 * 스레드 ID는 실행할 때마다 달라서 테스트는 첫 줄의 모양만 확인한다. 버전별 결과는 versions/ch10/Stop 에 있다.
 */
public class Legacy {
    public static void main(String[] args) throws Exception {
        Thread t = new Thread(() -> {
            try { Thread.sleep(5000); } catch (InterruptedException e) { System.out.println("interrupt 받음"); }
        });
        t.start();
        System.out.println("getId = " + t.getId());
        try {
            t.stop();
            System.out.println("stop 호출 성공");
        } catch (UnsupportedOperationException e) {
            System.out.println("stop: " + e);
        }
        t.interrupt();
        t.join();
    }
}
