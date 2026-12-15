package com.example.loanapp;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

/**
 * 기준일까지 갚을 회차를 찾아 수신 계좌에서 출금하고 충당한다.
 * 응답을 받지 못한 출금은 UNKNOWN으로 두고, 다음 실행 때 결과를 확인한 뒤에 처리한다.
 */
@Service
public class AutoTransferService {

    public record Result(String loanNo, int seq, String refNo, long due, long withdrawn, long interest, long principal,
                         String status, String message) {
    }

    /** 결과를 모르는 출금 요청(REQUESTED, UNKNOWN)이 있는 회차는 새로 출금하지 않는다. */
    private static final String FIND_DUE = """
            SELECT s.loan_no, s.seq, s.due_date, a.repay_account_no AS account_no,
                   s.interest - s.paid_interest AS interest_due, s.principal - s.paid_principal AS principal_due
              FROM loan_schedule s
              JOIN loan_account a ON a.loan_no = s.loan_no
             WHERE s.due_date <= ?
               AND s.status IN ('DUE', 'PARTIAL')
               AND a.status = 'ACTIVE'
               AND a.repay_account_no IS NOT NULL
               AND (? IS NULL OR s.loan_no = ?)
               AND NOT EXISTS (SELECT 1 FROM loan_transfer t
                                WHERE t.loan_no = s.loan_no AND t.seq = s.seq
                                  AND t.status IN ('REQUESTED', 'UNKNOWN'))
             ORDER BY s.loan_no, s.seq""";

    private final JdbcClient jdbc;
    private final DepositClient deposit;
    private final TransferService transfers;

    public AutoTransferService(JdbcClient jdbc, DepositClient deposit, TransferService transfers) {
        this.jdbc = jdbc;
        this.deposit = deposit;
        this.transfers = transfers;
    }

    /** loanNo가 null이면 모든 대출을, 아니면 그 대출만 처리한다. */
    public List<Result> run(LocalDate baseDate, String loanNo) {
        List<Result> results = new ArrayList<>(recover(baseDate, loanNo));
        List<DueInstallment> dues = jdbc.sql(FIND_DUE).params(baseDate, loanNo, loanNo)
                .query(DueInstallment.class).list();
        for (DueInstallment due : dues) {
            results.add(transfer(due, baseDate));
        }
        return results;
    }

    private Result transfer(DueInstallment due, LocalDate baseDate) {
        String refNo = transfers.start(due);
        DepositClient.TxResult tx;
        try {
            tx = deposit.withdraw(due.accountNo(), due.totalDue(), refNo);
        } catch (HttpClientErrorException e) {
            // 수신 시스템이 업무 오류로 거절했다. 출금은 처리되지 않았다.
            transfers.mark(refNo, "FAILED", e.getResponseBodyAsString());
            return new Result(due.loanNo(), due.seq(), refNo, due.totalDue(), 0, 0, 0, "FAILED", e.getResponseBodyAsString());
        } catch (RestClientException e) {
            // 응답을 받지 못했다. 출금이 처리되었는지 알 수 없다.
            String cause = e.getMostSpecificCause().toString();
            transfers.mark(refNo, "UNKNOWN", cause);
            return new Result(due.loanNo(), due.seq(), refNo, due.totalDue(), 0, 0, 0, "UNKNOWN", cause);
        }
        return complete(refNo, due, tx.amount(), tx.txId(), baseDate, "deposit tx " + tx.txId());
    }

    /** 결과 확인. 결과를 모르는 요청을 참조 번호로 수신 시스템에 조회해, 처리되었으면 충당하고 아니면 실패로 닫는다. */
    private List<Result> recover(LocalDate baseDate, String loanNo) {
        List<Result> results = new ArrayList<>();
        for (TransferService.Transfer t : transfers.pending(loanNo)) {
            List<DepositClient.RequestEntry> found;
            try {
                found = deposit.requests(t.refNo());
            } catch (RestClientException e) {
                results.add(new Result(t.loanNo(), t.seq(), t.refNo(), t.amount(), 0, 0, 0, t.status(),
                        "결과 확인 실패: " + e.getMostSpecificCause()));
                continue;
            }
            Optional<DepositClient.RequestEntry> withdrawal = found.stream()
                    .filter(e -> e.reqType().equals("WITHDRAW") && e.accountNo().equals(t.accountNo()))
                    .findFirst();
            if (withdrawal.isEmpty()) {
                transfers.mark(t.refNo(), "FAILED", "수신 시스템에 처리 기록 없음");
                results.add(new Result(t.loanNo(), t.seq(), t.refNo(), t.amount(), 0, 0, 0, "FAILED",
                        "수신 시스템에 처리 기록 없음"));
                continue;
            }
            DepositClient.RequestEntry w = withdrawal.get();
            DueInstallment due = transfers.due(t.loanNo(), t.seq(), t.accountNo());
            results.add(complete(t.refNo(), due, w.amount(), w.txId(), baseDate, "recovered, deposit tx " + w.txId()));
        }
        return results;
    }

    private Result complete(String refNo, DueInstallment due, long amount, long txId, LocalDate baseDate, String message) {
        TransferService.Completed c = transfers.complete(refNo, due, amount, txId, baseDate);
        if (c.releaseEventId() != null) {
            message += ", outbox event " + c.releaseEventId();
        }
        return new Result(due.loanNo(), due.seq(), refNo, due.totalDue(), amount, c.applied().interest(),
                c.applied().principal(), c.applied().status(), message);
    }
}
