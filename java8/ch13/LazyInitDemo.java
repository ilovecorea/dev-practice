// 처음 쓸 때 한 번만 만드는 객체: 홀더 클래스로 지연 초기화한다.
public class LazyInitDemo {

    static class RateTable {
        RateTable() {
            System.out.println("RateTable 생성: "
                    + Thread.currentThread().getName());
        }
    }

    // RateTableHolder 클래스는 get() 이 처음 호출될 때 초기화되고,
    // JVM 이 초기화를 한 번만 실행한다.
    static class RateTableHolder {
        static final RateTable INSTANCE = new RateTable();
    }

    static RateTable get() {
        return RateTableHolder.INSTANCE;
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("main 시작");
        Thread[] ts = new Thread[4];
        for (int i = 0; i < ts.length; i++) {
            ts[i] = new Thread(LazyInitDemo::get, "worker-" + i);
            ts[i].start();
        }
        for (Thread t : ts) {
            t.join();
        }
        System.out.println("같은 객체 = " + (get() == get()));
    }
}
