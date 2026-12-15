package com.example.deposit;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.RestClientException;

/** 수신 마감 작업. 일괄 입금(BULK_CREDIT)과 잔액 확정(BALANCE_CLOSE). */
@Service
public class ClosingService {

    record BulkLine(int lineNo, String accountNo, long amount, String refNo) {
    }

    public record Withdrawal(String refNo, long txId, long amount) {
    }

    private final JdbcClient jdbc;
    private final ClosingJobs jobs;
    private final AccountService accounts;
    private final LoanClient loan;
    private final TransactionTemplate tx;

    public ClosingService(JdbcClient jdbc, ClosingJobs jobs, AccountService accounts, LoanClient loan,
                          PlatformTransactionManager txManager) {
        this.jdbc = jdbc;
        this.jobs = jobs;
        this.accounts = accounts;
        this.loan = loan;
        this.tx = new TransactionTemplate(txManager);
    }

    public ClosingJobs.Job run(String jobId, LocalDate date) {
        return switch (jobId) {
            case "BULK_CREDIT" -> jobs.run(date, jobId, List.of(), () -> bulkCredit(date));
            case "BALANCE_CLOSE" -> jobs.run(date, jobId, balanceClosePredecessors(date), () -> balanceClose(date));
            default -> throw new ClosingException("JOB_NOT_FOUND", "수신 마감 작업이 아님: " + jobId);
        };
    }

    /** 일괄 입금. 참조 번호로 입금하므로 다시 실행해도 같은 줄은 한 번만 입금된다. */
    private String bulkCredit(LocalDate date) {
        List<BulkLine> lines = jdbc.sql("""
                        SELECT line_no, account_no, amount, ref_no FROM deposit_bulk_credit
                         WHERE biz_date = ? ORDER BY line_no""")
                .param(date).query(BulkLine.class).list();
        long sum = 0;
        for (BulkLine line : lines) {
            AccountService.TxResult t = accounts.deposit(line.accountNo(), line.amount(), line.refNo());
            jdbc.sql("UPDATE deposit_bulk_credit SET tx_id = ? WHERE biz_date = ? AND line_no = ?")
                    .params(t.txId(), date, line.lineNo()).update();
            sum += t.amount();
        }
        return "입금 " + lines.size() + "건, 합계 " + sum + "원";
    }

    /** 수신 일괄 입금, 여신 자동이체, 여신 아웃박스 전달이 끝나야 잔액을 확정한다. */
    private List<String> balanceClosePredecessors(LocalDate date) {
        List<String> notDone = new ArrayList<>();
        if (!jobs.isDone(date, "BULK_CREDIT")) {
            notDone.add("수신 BULK_CREDIT");
        }
        List<String> loanDone;
        try {
            loanDone = loan.closingJobs(date).stream().filter(j -> j.status().equals("DONE"))
                    .map(ClosingJobs.Job::jobId).toList();
        } catch (RestClientException e) {
            notDone.add("여신 작업 상태 조회 실패");
            return notDone;
        }
        for (String required : List.of("AUTO_TRANSFER", "OUTBOX_RELAY")) {
            if (!loanDone.contains(required)) {
                notDone.add("여신 " + required);
            }
        }
        return notDone;
    }

    /** 잔액 확정. 마지막 거래 번호와 계좌별 잔액을 기록한다. 다시 실행하면 그 영업일의 기록을 새로 쓴다. */
    private String balanceClose(LocalDate date) {
        return tx.execute(status -> {
            long lastTxId = jdbc.sql("SELECT NVL(MAX(tx_id), 0) FROM deposit_tx").query(Long.class).single();
            jdbc.sql("""
                            MERGE INTO deposit_close c
                            USING (SELECT ? AS biz_date, ? AS last_tx_id FROM DUAL) s ON (c.biz_date = s.biz_date)
                            WHEN MATCHED THEN UPDATE SET c.last_tx_id = s.last_tx_id, c.closed_at = SYSTIMESTAMP
                            WHEN NOT MATCHED THEN INSERT (biz_date, last_tx_id) VALUES (s.biz_date, s.last_tx_id)""")
                    .params(date, lastTxId).update();
            jdbc.sql("DELETE FROM deposit_daily_balance WHERE biz_date = ?").param(date).update();
            int count = jdbc.sql("""
                            INSERT INTO deposit_daily_balance (biz_date, account_no, balance)
                            SELECT ?, account_no, balance FROM deposit_account WHERE status = 'ACTIVE'""")
                    .param(date).update();
            return "확정 계좌 " + count + "개, 마지막 거래 번호 " + lastTxId;
        });
    }

    /** 그 영업일에 확정한 거래 가운데 자동이체 출금(참조 번호 AT로 시작, 취소되지 않은 것). 대사에 쓴다. */
    public List<Withdrawal> withdrawals(LocalDate date) {
        Long to = jdbc.sql("SELECT last_tx_id FROM deposit_close WHERE biz_date = ?").param(date)
                .query(Long.class).optional()
                .orElseThrow(() -> new ClosingException("CLOSE_NOT_DONE", date + " 잔액 확정 전"));
        long from = jdbc.sql("SELECT NVL(MAX(last_tx_id), 0) FROM deposit_close WHERE biz_date < ?").param(date)
                .query(Long.class).single();
        return jdbc.sql("""
                        SELECT ref_no, tx_id, amount FROM deposit_tx
                         WHERE tx_id > ? AND tx_id <= ? AND tx_type = 'WITHDRAW'
                           AND ref_no LIKE 'AT%' AND cancel_tx_id IS NULL
                         ORDER BY tx_id""")
                .params(from, to).query(Withdrawal.class).list();
    }
}
