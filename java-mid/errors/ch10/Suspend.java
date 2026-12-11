// 중급 10편 "Thread.stop()과 suspend()" 절.
// Thread.suspend() 와 resume() 은 Java 17과 21에서 제거 예정 API였고, Java 25에서 제거되었다.
public class Suspend {
    public static void main(String[] args) {
        Thread t = new Thread(() -> {});
        t.suspend();
    }
}
