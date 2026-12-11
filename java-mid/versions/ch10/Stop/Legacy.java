// 중급 10편 "Thread.stop()과 suspend()" 절. 글에 실린 코드 그대로다.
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
