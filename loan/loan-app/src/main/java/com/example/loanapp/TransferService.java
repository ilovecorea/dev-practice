package com.example.loanapp;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 출금 요청 기록(loan_transfer)과, 출금된 금액의 충당. */
@Service
public class TransferService {

    public record Transfer(String refNo, String loanNo, int seq, String accountNo, long amount, String status) {
    }

    public record Completed(RepaymentService.Applied applied, Long releaseEventId) {
    }

    private final JdbcClient jdbc;
    private final RepaymentService repayment;
    private final CollateralService collateral;

    public TransferService(JdbcClient jdbc, RepaymentService repayment, CollateralService collateral) {
        this.jdbc = jdbc;
        this.repayment = repayment;
        this.collateral = collateral;
    }

    /** 수신 시스템에 보내기 전에 요청을 기록하고 커밋한다. 참조 번호는 요청마다 새로 채번한다. */
    @Transactional
    public String start(DueInstallment due) {
        String refNo = jdbc.sql("SELECT 'AT' || LPAD(transfer_seq.NEXTVAL, 10, '0') FROM DUAL").query(String.class).single();
        jdbc.sql("""
                        INSERT INTO loan_transfer (ref_no, loan_no, seq, account_no, amount, status)
                        VALUES (?, ?, ?, ?, ?, 'REQUESTED')""")
                .params(refNo, due.loanNo(), due.seq(), due.accountNo(), due.totalDue()).update();
        return refNo;
    }

    public void mark(String refNo, String status, String message) {
        jdbc.sql("UPDATE loan_transfer SET status = ?, message = SUBSTR(?, 1, 200), updated_at = SYSTIMESTAMP WHERE ref_no = ?")
                .params(status, message, refNo).update();
    }

    /** 충당, 요청 완료 표시, 완제된 담보대출의 질권 해제 이벤트 기록을 한 트랜잭션으로 처리한다. */
    @Transactional
    public Completed complete(String refNo, DueInstallment due, long amount, long depositTxId, LocalDate baseDate) {
        RepaymentService.Applied applied = repayment.apply(due, amount, baseDate, depositTxId);
        jdbc.sql("""
                        UPDATE loan_transfer SET status = 'DONE', deposit_tx_id = ?, updated_at = SYSTIMESTAMP
                         WHERE ref_no = ?""")
                .params(depositTxId, refNo).update();
        Optional<Long> eventId = collateral.requestReleaseIfPaidOff(due.loanNo());
        return new Completed(applied, eventId.orElse(null));
    }

    public java.util.List<Transfer> pending(String loanNo) {
        return jdbc.sql("""
                        SELECT ref_no, loan_no, seq, account_no, amount, status
                          FROM loan_transfer
                         WHERE status IN ('REQUESTED', 'UNKNOWN') AND (? IS NULL OR loan_no = ?)
                         ORDER BY ref_no""")
                .params(loanNo, loanNo).query(Transfer.class).list();
    }

    public DueInstallment due(String loanNo, int seq, String accountNo) {
        return jdbc.sql("""
                        SELECT loan_no, seq, due_date, ? AS account_no,
                               interest - paid_interest AS interest_due, principal - paid_principal AS principal_due
                          FROM loan_schedule WHERE loan_no = ? AND seq = ?""")
                .params(accountNo, loanNo, seq).query(DueInstallment.class).single();
    }
}
