package com.example.core.batch;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 일말 잔액 배치: 영업일 마감 시점의 계좌별 잔액을 daily_balance 에 옮겨 적는다.
 * 계좌번호 범위를 파트로 나누고, 파트마다 chunk 건씩 커밋하며 진행 위치를 batch_run 에 남긴다.
 */
@Component
public class DailyBalanceJob {

    static final String JOB = "DAILY_BALANCE";
    private static final Logger log = LoggerFactory.getLogger(DailyBalanceJob.class);

    record Row(String accountNo, long balance) {
    }

    /** 커밋 한 번에 처리한 건수와 마지막 계좌번호를 담는다. */
    record Chunk(int count, String lastKey) {
    }

    record Part(int partNo, String fromKey, String toKey, String status, String lastKey, long processed) {
    }

    private final JdbcClient jdbc;
    private final JdbcTemplate jdbcTemplate;
    private final TransactionTemplate tx;

    public DailyBalanceJob(JdbcClient jdbc, JdbcTemplate jdbcTemplate, PlatformTransactionManager txManager) {
        this.jdbc = jdbc;
        this.jdbcTemplate = jdbcTemplate;
        this.tx = new TransactionTemplate(txManager);
    }

    /** 배치를 실행한다. 모든 파트가 완료되면 true. */
    public boolean run(String bizDate, int parts, int chunk, String failAt) throws Exception {
        List<Part> list = prepareParts(bizDate, parts);
        ExecutorService pool = Executors.newFixedThreadPool(list.size());
        try {
            List<Future<Boolean>> results = new ArrayList<>();
            for (Part p : list) {
                results.add(pool.submit(() -> runPart(bizDate, p, chunk, failAt)));
            }
            boolean ok = true;
            for (Future<Boolean> f : results) {
                ok &= f.get();
            }
            return ok;
        } finally {
            pool.shutdown();
        }
    }

    /** 처음 실행이면 계좌번호 범위를 파트로 나눠 이력을 만들고, 다시 실행이면 남아 있는 이력을 읽는다. */
    private List<Part> prepareParts(String bizDate, int parts) {
        List<Part> existing = loadParts(bizDate);
        if (!existing.isEmpty()) {
            log.info("이전 실행 이력 {}건을 이어서 실행한다", existing.size());
            return existing;
        }
        // NTILE 로 계좌번호를 건수가 같은 범위로 나눈다.
        List<String[]> ranges = jdbc.sql("""
                SELECT MIN(account_no), MAX(account_no) FROM (
                  SELECT account_no, NTILE(?) OVER (ORDER BY account_no) AS part FROM account)
                GROUP BY part ORDER BY part""")
                .param(parts)
                .query((rs, i) -> new String[] {rs.getString(1), rs.getString(2)})
                .list();
        tx.executeWithoutResult(s -> {
            for (int i = 0; i < ranges.size(); i++) {
                jdbc.sql("""
                        INSERT INTO batch_run (job_name, biz_date, part_no, from_key, to_key, status, started_at)
                        VALUES (?, ?, ?, ?, ?, 'RUNNING', ?)""")
                        .params(JOB, bizDate, i + 1, ranges.get(i)[0], ranges.get(i)[1], Timestamp.valueOf(LocalDateTime.now()))
                        .update();
            }
        });
        return loadParts(bizDate);
    }

    private List<Part> loadParts(String bizDate) {
        return jdbc.sql("""
                SELECT part_no, from_key, to_key, status, last_key, processed FROM batch_run
                WHERE job_name = ? AND biz_date = ? ORDER BY part_no""")
                .params(JOB, bizDate)
                .query(Part.class).list();
    }

    private boolean runPart(String bizDate, Part p, int chunk, String failAt) {
        if (p.status().equals("COMPLETED")) {
            log.info("파트 {}: 이미 완료되어 건너뛴다", p.partNo());
            return true;
        }
        // 재시작이면 마지막으로 커밋한 계좌번호 다음부터, 처음이면 범위의 시작부터 읽는다.
        String last = p.lastKey();
        long processed = p.processed();
        long started = System.nanoTime();
        log.info("파트 {} 시작: {} ~ {}, 이어서 시작할 위치 {}", p.partNo(), p.fromKey(), p.toKey(), last == null ? "처음" : last);
        try {
            while (true) {
                final String after = last;
                Chunk done = tx.execute(s -> processChunk(bizDate, p, after, chunk, failAt));
                if (done.count() == 0) {
                    break;
                }
                processed += done.count();
                last = done.lastKey();
            }
            final long total = processed;
            jdbc.sql("""
                    UPDATE batch_run SET status = 'COMPLETED', ended_at = ?, error_msg = NULL
                    WHERE job_name = ? AND biz_date = ? AND part_no = ?""")
                    .params(Timestamp.valueOf(LocalDateTime.now()), JOB, bizDate, p.partNo()).update();
            log.info("파트 {} 완료: 누적 {}건, {}ms", p.partNo(), total, (System.nanoTime() - started) / 1_000_000);
            return true;
        } catch (RuntimeException e) {
            String msg = e.getMessage() == null ? e.toString() : e.getMessage();
            jdbc.sql("""
                    UPDATE batch_run SET status = 'FAILED', ended_at = ?, error_msg = ?
                    WHERE job_name = ? AND biz_date = ? AND part_no = ?""")
                    .params(Timestamp.valueOf(LocalDateTime.now()), msg.length() > 200 ? msg.substring(0, 200) : msg,
                            JOB, bizDate, p.partNo()).update();
            log.error("파트 {} 실패: 마지막 커밋 위치 {}, {}", p.partNo(), last == null ? "없음" : last, msg);
            return false;
        }
    }

    /** chunk 건을 읽어 일말 잔액에 넣고, 같은 트랜잭션에서 진행 위치를 갱신한다. */
    private Chunk processChunk(String bizDate, Part p, String after, int chunk, String failAt) {
        // 현재 잔액에서 마감한 영업일보다 뒤의 거래를 되돌려, 마감한 영업일의 일말 잔액을 구한다.
        List<Row> rows = jdbc.sql("""
                SELECT a.account_no,
                       a.balance - NVL((SELECT SUM(CASE h.dc_type WHEN 'D' THEN h.amount ELSE -h.amount END)
                                        FROM tx_history h
                                        WHERE h.account_no = a.account_no AND h.biz_date > ?), 0) AS balance
                FROM account a
                WHERE a.account_no >= ? AND a.account_no <= ? AND (? IS NULL OR a.account_no > ?)
                ORDER BY a.account_no FETCH FIRST ? ROWS ONLY""")
                .params(bizDate, p.fromKey(), p.toKey(), after, after, chunk)
                .query(Row.class).list();
        if (rows.isEmpty()) {
            return new Chunk(0, after);
        }
        for (Row r : rows) {
            if (r.accountNo().equals(failAt)) {
                throw new IllegalStateException("처리 중 오류(실습용): " + r.accountNo());
            }
        }
        jdbcTemplate.batchUpdate("INSERT INTO daily_balance (biz_date, account_no, balance) VALUES (?, ?, ?)",
                rows, rows.size(), (ps, r) -> {
                    ps.setString(1, bizDate);
                    ps.setString(2, r.accountNo());
                    ps.setLong(3, r.balance());
                });
        String lastKey = rows.getLast().accountNo();
        jdbc.sql("""
                UPDATE batch_run SET last_key = ?, processed = processed + ?
                WHERE job_name = ? AND biz_date = ? AND part_no = ?""")
                .params(lastKey, rows.size(), JOB, bizDate, p.partNo()).update();
        return new Chunk(rows.size(), lastKey);
    }
}
