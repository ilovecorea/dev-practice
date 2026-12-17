// volatile 이 없는 플래그는 다른 스레드가 바꿔도 반복문이 끝나지 않을 수 있다.
public class VisibilityDemo {

    static boolean stop;                 // volatile 이 없다
    static volatile boolean stopVolatile;

    public static void main(String[] args) throws InterruptedException {
        Thread plain = new Thread(() -> {
            long n = 0;
            while (!stop) {
                n++;
            }
            System.out.println("plain 종료: " + n);
        });
        Thread marked = new Thread(() -> {
            long n = 0;
            while (!stopVolatile) {
                n++;
            }
            System.out.println("volatile 종료");
        });
        plain.setDaemon(true);
        plain.start();
        marked.start();

        Thread.sleep(1000);              // 반복문이 JIT 로 컴파일될 시간을 준다
        stop = true;
        stopVolatile = true;
        plain.join(2000);
        marked.join(2000);
        System.out.println("plain 살아 있음 = " + plain.isAlive()
                + ", volatile 살아 있음 = " + marked.isAlive());
    }
}
