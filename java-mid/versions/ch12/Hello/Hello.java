// 중급 12편 "가상 스레드 만들기" 절. 글에 실린 코드 그대로다.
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
