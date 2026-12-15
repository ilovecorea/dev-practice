package com.example.deposit;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * 마감 작업 상태(closing_job)를 기록하고 작업을 실행한다.
 * 선행 작업이 끝나지 않았으면 실행하지 않고, 실행 중인 작업은 다시 시작하지 않는다.
 * 끝난 작업(DONE, FAILED)은 다시 실행할 수 있다. 그래서 작업 내용은 다시 실행해도 결과가 같게 만든다.
 */
@Component
public class ClosingJobs {

    private static final Logger log = LoggerFactory.getLogger(ClosingJobs.class);

    public record Job(String jobId, String status, String message) {
    }

    private final JdbcClient jdbc;
    private final boolean checkPredecessors;

    public ClosingJobs(JdbcClient jdbc, @Value("${closing.check-predecessors:true}") boolean checkPredecessors) {
        this.jdbc = jdbc;
        this.checkPredecessors = checkPredecessors;
    }

    public List<Job> list(LocalDate date) {
        return jdbc.sql("SELECT job_id, status, message FROM closing_job WHERE biz_date = ? ORDER BY started_at")
                .param(date).query(Job.class).list();
    }

    public boolean isDone(LocalDate date, String jobId) {
        return jdbc.sql("SELECT COUNT(*) FROM closing_job WHERE biz_date = ? AND job_id = ? AND status = 'DONE'")
                .params(date, jobId).query(Integer.class).single() > 0;
    }

    /** notDone은 끝나지 않은 선행 작업 목록이다. 비어 있어야 실행한다. */
    public Job run(LocalDate date, String jobId, List<String> notDone, Supplier<String> work) {
        if (!notDone.isEmpty()) {
            if (checkPredecessors) {
                throw new ClosingException("PRECEDING_JOB_NOT_DONE", jobId + " 선행 작업 미완료: " + notDone);
            }
            log.warn("{} {} 선행 작업 확인 생략, 미완료 {}", date, jobId, notDone);
        }
        start(date, jobId);
        log.info("{} {} 시작", date, jobId);
        try {
            String message = work.get();
            finish(date, jobId, "DONE", message);
            log.info("{} {} 완료: {}", date, jobId, message);
            return new Job(jobId, "DONE", message);
        } catch (RuntimeException e) {
            finish(date, jobId, "FAILED", e.getMessage());
            log.error("{} {} 실패: {}", date, jobId, e.getMessage());
            return new Job(jobId, "FAILED", e.getMessage());
        }
    }

    private void start(LocalDate date, String jobId) {
        int updated = jdbc.sql("""
                        UPDATE closing_job SET status = 'RUNNING', message = NULL, started_at = SYSTIMESTAMP, ended_at = NULL
                         WHERE biz_date = ? AND job_id = ? AND status <> 'RUNNING'""")
                .params(date, jobId).update();
        if (updated == 1) {
            return;
        }
        int exists = jdbc.sql("SELECT COUNT(*) FROM closing_job WHERE biz_date = ? AND job_id = ?")
                .params(date, jobId).query(Integer.class).single();
        if (exists > 0) {
            throw new ClosingException("ALREADY_RUNNING", jobId + " 실행 중");
        }
        jdbc.sql("INSERT INTO closing_job (biz_date, job_id, status, started_at) VALUES (?, ?, 'RUNNING', SYSTIMESTAMP)")
                .params(date, jobId).update();
    }

    private void finish(LocalDate date, String jobId, String status, String message) {
        jdbc.sql("""
                        UPDATE closing_job SET status = ?, message = SUBSTR(?, 1, 200), ended_at = SYSTIMESTAMP
                         WHERE biz_date = ? AND job_id = ?""")
                .params(status, message, date, jobId).update();
    }
}
