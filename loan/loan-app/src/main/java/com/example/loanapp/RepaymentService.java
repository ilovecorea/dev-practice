package com.example.loanapp;

import java.time.LocalDate;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 출금된 금액을 회차에 충당한다. 이자에 먼저 쓰고, 남은 금액을 원금에 쓴다. */
@Service
public class RepaymentService {

    public record Applied(long interest, long principal, String status) {
    }

    private final JdbcClient jdbc;

    public RepaymentService(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional
    public Applied apply(DueInstallment due, long amount, LocalDate repayDate, long depositTxId) {
        long interest = Math.min(amount, due.interestDue());
        long principal = Math.min(amount - interest, due.principalDue());
        String status = (interest == due.interestDue() && principal == due.principalDue()) ? "PAID" : "PARTIAL";
        jdbc.sql("""
                        UPDATE loan_schedule
                           SET paid_interest = paid_interest + ?, paid_principal = paid_principal + ?, status = ?
                         WHERE loan_no = ? AND seq = ?""")
                .params(interest, principal, status, due.loanNo(), due.seq()).update();
        jdbc.sql("""
                        UPDATE loan_account
                           SET balance = balance - ?, status = CASE WHEN balance - ? = 0 THEN 'CLOSED' ELSE status END
                         WHERE loan_no = ?""")
                .params(principal, principal, due.loanNo()).update();
        jdbc.sql("""
                        INSERT INTO loan_repayment (repay_id, loan_no, seq, repay_date, interest, principal, account_no, deposit_tx_id)
                        VALUES (repayment_seq.NEXTVAL, ?, ?, ?, ?, ?, ?, ?)""")
                .params(due.loanNo(), due.seq(), repayDate, interest, principal, due.accountNo(), depositTxId).update();
        return new Applied(interest, principal, status);
    }
}
