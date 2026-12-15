import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 입금 거래(잔액 UPDATE, 거래 로그 INSERT, COMMIT)를 목표 TPS로 보내고 응답시간을 잰다.
 * 사용: java -cp lib/postgresql-42.7.15.jar PocLoad.java <연결 수> <목표 TPS> <측정 초> <synchronous_commit 값>
 * 응답시간은 거래를 보내기로 예정한 시각부터 커밋이 끝난 시각까지다. 연결이 모자라 거래가 밀리면 밀린 시간도 응답시간에 들어간다.
 */
public class PocLoad {

    static final String URL = "jdbc:postgresql://127.0.0.1:15432/postgres?user=postgres";
    static final int WARMUP_SECONDS = 5;

    public static void main(String[] args) throws Exception {
        int connections = Integer.parseInt(args[0]);
        int targetTps = Integer.parseInt(args[1]);
        int seconds = Integer.parseInt(args[2]);
        String syncCommit = args[3];

        long intervalNanos = 1_000_000_000L * connections / targetTps;
        long start = System.nanoTime() + 500_000_000L;
        long measureFrom = start + WARMUP_SECONDS * 1_000_000_000L;
        long end = measureFrom + seconds * 1_000_000_000L;
        List<Long> latencies = Collections.synchronizedList(new ArrayList<>());
        AtomicInteger done = new AtomicInteger();

        List<Thread> workers = new ArrayList<>();
        for (int i = 0; i < connections; i++) {
            long offset = intervalNanos * i / connections;
            Thread t = Thread.ofPlatform().start(() -> {
                try (Connection c = DriverManager.getConnection(URL)) {
                    c.createStatement().execute("SET synchronous_commit = " + syncCommit);
                    c.setAutoCommit(false);
                    PreparedStatement upd = c.prepareStatement("UPDATE account SET balance = balance + ? WHERE id = ?");
                    PreparedStatement ins = c.prepareStatement("INSERT INTO txn_log (account_id, amount) VALUES (?, ?)");
                    for (long k = 0; ; k++) {
                        long scheduled = start + offset + k * intervalNanos;
                        if (scheduled >= end) {
                            break;
                        }
                        long wait = scheduled - System.nanoTime();
                        if (wait > 0) {
                            Thread.sleep(wait / 1_000_000, (int) (wait % 1_000_000));
                        }
                        int id = ThreadLocalRandom.current().nextInt(1, 1001);
                        upd.setLong(1, 1000);
                        upd.setInt(2, id);
                        upd.executeUpdate();
                        ins.setInt(1, id);
                        ins.setLong(2, 1000);
                        ins.executeUpdate();
                        c.commit();
                        long finished = System.nanoTime();
                        if (scheduled >= measureFrom) {
                            latencies.add(finished - scheduled);
                            done.incrementAndGet();
                        }
                    }
                } catch (Exception e) {
                    throw new IllegalStateException(e);
                }
            });
            workers.add(t);
        }
        long measureEndActual = 0;
        for (Thread t : workers) {
            t.join();
        }
        measureEndActual = System.nanoTime();

        List<Long> sorted = new ArrayList<>(latencies);
        Collections.sort(sorted);
        double elapsed = (measureEndActual - measureFrom) / 1e9;
        System.out.printf("synchronous_commit=%s 연결=%d 목표=%d TPS 거래=%d건 처리량=%.1f TPS p50=%.1fms p95=%.1fms p99=%.1fms%n",
                syncCommit, connections, targetTps, done.get(), done.get() / elapsed,
                pct(sorted, 50), pct(sorted, 95), pct(sorted, 99));
    }

    static double pct(List<Long> sorted, int p) {
        int i = (int) Math.ceil(sorted.size() * p / 100.0) - 1;
        return sorted.get(Math.max(i, 0)) / 1e6;
    }
}
