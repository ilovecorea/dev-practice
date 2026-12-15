package com.example.loanapp;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.RestClientException;

/** 여신 마감 작업. 자동이체(AUTO_TRANSFER), 아웃박스 전달(OUTBOX_RELAY), 연체 판정(DELINQUENCY), 대사(RECON). */
@Service
public class ClosingService {

    record LoanSide(String refNo, long amount) {
    }

    private final JdbcClient jdbc;
    private final ClosingJobs jobs;
    private final AutoTransferService autoTransfer;
    private final OutboxService outbox;
    private final DepositClient deposit;
    private final TransactionTemplate tx;

    public ClosingService(JdbcClient jdbc, ClosingJobs jobs, AutoTransferService autoTransfer, OutboxService outbox,
                          DepositClient deposit, PlatformTransactionManager txManager) {
        this.jdbc = jdbc;
        this.jobs = jobs;
        this.autoTransfer = autoTransfer;
        this.outbox = outbox;
        this.deposit = deposit;
        this.tx = new TransactionTemplate(txManager);
    }

    public ClosingJobs.Job run(String jobId, LocalDate date) {
        return switch (jobId) {
            case "AUTO_TRANSFER" -> jobs.run(date, jobId, depositNotDone(date, "BULK_CREDIT"), () -> autoTransfer(date));
            case "OUTBOX_RELAY" -> jobs.run(date, jobId, localNotDone(date, "AUTO_TRANSFER"), this::outboxRelay);
            case "DELINQUENCY" -> jobs.run(date, jobId, localNotDone(date, "AUTO_TRANSFER"), () -> delinquency(date));
            case "RECON" -> {
                List<String> notDone = new ArrayList<>(localNotDone(date, "AUTO_TRANSFER"));
                notDone.addAll(depositNotDone(date, "BALANCE_CLOSE"));
                yield jobs.run(date, jobId, notDone, () -> recon(date));
            }
            default -> throw new ClosingException("JOB_NOT_FOUND", "여신 마감 작업이 아님: " + jobId);
        };
    }

    private List<String> localNotDone(LocalDate date, String jobId) {
        return jobs.isDone(date, jobId) ? List.of() : List.of("여신 " + jobId);
    }

    private List<String> depositNotDone(LocalDate date, String jobId) {
        try {
            boolean done = deposit.closingJobs(date).stream()
                    .anyMatch(j -> j.jobId().equals(jobId) && j.status().equals("DONE"));
            return done ? List.of() : List.of("수신 " + jobId);
        } catch (RestClientException e) {
            return List.of("수신 작업 상태 조회 실패");
        }
    }

    /** 결과를 모르는 출금(UNKNOWN)이 남으면 실패로 끝내 뒤 작업이 실행되지 않게 한다. */
    private String autoTransfer(LocalDate date) {
        List<AutoTransferService.Result> results = autoTransfer.run(date, null);
        Map<String, Integer> counts = new TreeMap<>();
        results.forEach(r -> counts.merge(r.status(), 1, Integer::sum));
        String summary = "자동이체 " + results.size() + "건 " + counts;
        if (counts.getOrDefault("UNKNOWN", 0) > 0) {
            throw new IllegalStateException(summary + ", 결과를 모르는 출금이 남음");
        }
        return summary;
    }

    /** 보내지 못한 이벤트가 남으면 실패로 끝낸다. 남은 돈 입금 이벤트는 수신 잔액 확정 전에 처리되어야 한다. */
    private String outboxRelay() {
        List<OutboxService.Sent> sent = outbox.relay();
        long failed = sent.stream().filter(s -> !s.status().equals("SENT")).count();
        String summary = "전달 " + (sent.size() - failed) + "건, 미전달 " + failed + "건";
        if (failed > 0) {
            throw new IllegalStateException(summary);
        }
        return summary;
    }

    /** 상환일까지 다 갚지 못한 회차를 연체로 판정한다. 다시 실행하면 그 영업일의 판정을 새로 쓴다. */
    private String delinquency(LocalDate date) {
        return tx.execute(status -> {
            jdbc.sql("DELETE FROM loan_delinquency WHERE biz_date = ?").param(date).update();
            jdbc.sql("""
                            INSERT INTO loan_delinquency (biz_date, loan_no, seq, due_date, unpaid)
                            SELECT ?, s.loan_no, s.seq, s.due_date, s.payment - s.paid_principal - s.paid_interest
                              FROM loan_schedule s JOIN loan_account a ON a.loan_no = s.loan_no
                             WHERE a.status IN ('ACTIVE', 'ACCELERATED') AND s.due_date <= ? AND s.status <> 'PAID'""")
                    .params(date, date).update();
            Map<String, Object> row = jdbc.sql("""
                            SELECT COUNT(*) AS cnt, NVL(SUM(unpaid), 0) AS amount
                              FROM loan_delinquency WHERE biz_date = ?""")
                    .param(date).query().singleRow();
            return "연체 회차 " + row.get("CNT") + "건, 미납 " + row.get("AMOUNT") + "원";
        });
    }

    /**
     * 자동이체 대사. 여신이 그 영업일에 자동이체로 충당한 금액과, 수신이 그 영업일에 확정한 자동이체 출금을 참조 번호로 맞춘다.
     * 다시 실행하면 그 영업일의 결과를 새로 쓴다.
     */
    private String recon(LocalDate date) {
        List<LoanSide> loanSide = jdbc.sql("""
                        SELECT t.ref_no, SUM(r.interest + r.principal) AS amount
                          FROM loan_repayment r JOIN loan_transfer t ON t.deposit_tx_id = r.deposit_tx_id
                         WHERE r.repay_date = ?
                         GROUP BY t.ref_no""")
                .param(date).query(LoanSide.class).list();
        Map<String, Long> depositSide = new LinkedHashMap<>();
        deposit.closedWithdrawals(date).forEach(w -> depositSide.put(w.refNo(), w.amount()));

        Map<String, String> results = new TreeMap<>();
        Map<String, long[]> amounts = new TreeMap<>();
        for (LoanSide l : loanSide) {
            Long d = depositSide.remove(l.refNo());
            String result = d == null ? "LOAN_ONLY" : d == l.amount() ? "MATCH" : "AMOUNT_DIFF";
            results.put(l.refNo(), result);
            amounts.put(l.refNo(), new long[] {l.amount(), d == null ? -1 : d});
        }
        depositSide.forEach((ref, amount) -> {
            results.put(ref, "DEPOSIT_ONLY");
            amounts.put(ref, new long[] {-1, amount});
        });
        return tx.execute(status -> {
            jdbc.sql("DELETE FROM loan_recon WHERE biz_date = ?").param(date).update();
            results.forEach((ref, result) -> {
                long[] a = amounts.get(ref);
                jdbc.sql("""
                                INSERT INTO loan_recon (biz_date, ref_no, loan_amount, deposit_amount, result)
                                VALUES (?, ?, ?, ?, ?)""")
                        .params(date, ref, a[0] < 0 ? null : a[0], a[1] < 0 ? null : a[1], result).update();
            });
            long mismatch = results.values().stream().filter(r -> !r.equals("MATCH")).count();
            return "대사 " + results.size() + "건, 일치 " + (results.size() - mismatch) + "건, 불일치 " + mismatch + "건";
        });
    }
}
