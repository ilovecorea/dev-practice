package com.example.loanapp;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

/**
 * 은행으로부터의 상계. 은행여신거래기본약관(가계용) 제11조와 제14조를 실습 규칙으로 옮겼다.
 * 1) 채무자의 예금을 지급정지하고 그 사실을 알린 뒤 상계를 통지한다.
 * 2) 상계 통지가 도달한 날까지 이자와 지연배상금을 계산하고, 지급정지한 예금으로 대출을 갚는다.
 */
@Service
public class SetoffService {

    public record Excluded(String accountNo, String reason) {
    }

    public record NoticeResult(String loanNo, LocalDate sentDate, List<DepositClient.Hold> holds,
                               List<Excluded> excluded, long payoffAtSentDate) {
    }

    public record Used(String accountNo, long holdId, String productType, long taken, Long depositTxId,
                       long surplus, Long surplusTxId) {
    }

    public record SetoffResult(String loanNo, LocalDate arrivalDate, long lateCharge, long interest, long principal,
                               List<Used> used, List<Long> releasedHolds, String loanStatus, long loanBalance) {
    }

    record LoanInfo(String customerNo, String status, LocalDate maturityDate, String repayAccountNo) {
    }

    private final JdbcClient jdbc;
    private final DepositClient deposit;
    private final PayoffCalculator calculator;

    public SetoffService(JdbcClient jdbc, DepositClient deposit, PayoffCalculator calculator) {
        this.jdbc = jdbc;
        this.deposit = deposit;
        this.calculator = calculator;
    }

    /** 변제기가 온 대출에 대해 채무자의 예금을 지급정지하고, 지급정지 사실과 상계를 통지한다. */
    public NoticeResult notice(String loanNo, LocalDate sentDate) {
        LoanInfo loan = loan(loanNo);
        if (!loan.status().equals("ACCELERATED") && loan.maturityDate().isAfter(sentDate)) {
            throw new IllegalArgumentException("변제기가 오지 않은 대출: " + loanNo);
        }
        String refNo = refNo(loanNo);
        List<DepositClient.Hold> holds = new ArrayList<>();
        List<Excluded> excluded = new ArrayList<>();
        for (DepositClient.CustomerAccount a : deposit.customerAccounts(loan.customerNo())) {
            if (!a.status().equals("ACTIVE")) {
                continue;
            }
            if (a.pledged()) {
                // 다른 대출의 담보로 질권이 설정된 예금은 그 질권으로 정리하므로 상계 대상에서 뺀다.
                excluded.add(new Excluded(a.accountNo(), "PLEDGED"));
                continue;
            }
            holds.add(deposit.hold(a.accountNo(), refNo));
        }
        String accounts = holds.stream().map(DepositClient.Hold::accountNo).toList().toString();
        insertNotice(loanNo, "HOLD", sentDate, null, "상계에 앞서 예금 지급정지: " + accounts);
        insertNotice(loanNo, "SETOFF", sentDate, null, "대출 " + loanNo + "와 예금 " + accounts + "를 상계함");
        return new NoticeResult(loanNo, sentDate, holds, excluded, calculator.calculate(loanNo, sentDate).total());
    }

    /** 상계 통지가 채무자에게 도달한 날(arrivalDate)을 기준으로 계산하고 상계한다. */
    public SetoffResult execute(String loanNo, LocalDate arrivalDate) {
        LoanInfo loan = loan(loanNo);
        Payoff payoff = calculator.calculate(loanNo, arrivalDate);
        String refNo = refNo(loanNo);
        List<DepositClient.CustomerAccount> held = deposit.customerAccounts(loan.customerNo()).stream()
                .filter(a -> a.holdId() != null && refNo.equals(a.holdRefNo()))
                // 정기예금을 먼저 쓰고, 입출금이 자유로운 예금은 모자랄 때만 쓴다(실습에서 정한 순서).
                .sorted(Comparator.comparing((DepositClient.CustomerAccount a) -> !a.productType().equals("TIME"))
                        .thenComparing(DepositClient.CustomerAccount::accountNo))
                .toList();

        long need = payoff.total();
        long collected = 0;
        List<Used> used = new ArrayList<>();
        List<Long> released = new ArrayList<>();
        Long firstTxId = null;
        String firstAccount = null;
        for (DepositClient.CustomerAccount a : held) {
            long remaining = need - collected;
            if (remaining == 0 || a.balance() == 0) {
                deposit.releaseHold(a.holdId());
                released.add(a.holdId());
                continue;
            }
            long taken;
            Long txId;
            long surplus = 0;
            Long surplusTxId = null;
            if (a.productType().equals("TIME")) {
                // 정기예금은 일부만 지급할 수 없으므로 해지하고, 남는 돈은 대출의 상환 계좌에 입금한다.
                DepositClient.CloseResult closed = deposit.closeHeld(a.accountNo(), a.holdId(), refNo);
                txId = closed.txId();
                taken = Math.min(closed.amount(), remaining);
                surplus = closed.amount() - taken;
                if (surplus > 0) {
                    surplusTxId = deposit.deposit(loan.repayAccountNo(), surplus, refNo).txId();
                }
            } else {
                DepositClient.TxResult tx = deposit.withdrawHeld(a.accountNo(), remaining, a.holdId(), refNo);
                txId = tx.txId();
                taken = tx.amount();
                deposit.releaseHold(a.holdId());
                released.add(a.holdId());
            }
            collected += taken;
            if (firstTxId == null) {
                firstTxId = txId;
                firstAccount = a.accountNo();
            }
            used.add(new Used(a.accountNo(), a.holdId(), a.productType(), taken, txId, surplus, surplusTxId));
            jdbc.sql("""
                            INSERT INTO loan_setoff (setoff_id, loan_no, account_no, hold_id, arrival_date, amount,
                                                     deposit_tx_id, surplus, surplus_tx_id)
                            VALUES (setoff_seq.NEXTVAL, ?, ?, ?, ?, ?, ?, ?, ?)""")
                    .params(loanNo, a.accountNo(), a.holdId(), Date.valueOf(arrivalDate), taken, txId, surplus,
                            surplusTxId)
                    .update();
        }
        Applied applied = applyInOrder(payoff, collected, arrivalDate, firstAccount, firstTxId);
        record Status(String status, long balance) {
        }
        Status s = jdbc.sql("SELECT status, balance FROM loan_account WHERE loan_no = ?").param(loanNo)
                .query(Status.class).single();
        return new SetoffResult(loanNo, arrivalDate, applied.lateCharge, applied.interest, applied.principal, used,
                released, s.status(), s.balance());
    }

    record Applied(long lateCharge, long interest, long principal) {
    }

    /** 받은 금액을 지연배상금, 이자, 원금 순서로 충당하고 회차마다 상환 내역을 남긴다(약관 제14조 제1항의 비용, 이자, 원금 순서). */
    private Applied applyInOrder(Payoff payoff, long amount, LocalDate date, String accountNo, Long txId) {
        long late = Math.min(amount, payoff.lateCharge());
        long interest = Math.min(amount - late, payoff.interest());
        long principal = Math.min(amount - late - interest, payoff.principal());
        long lateLeft = late;
        long interestLeft = interest;
        long principalLeft = principal;
        for (Payoff.Line l : payoff.lines()) {
            long lc = Math.min(lateLeft, l.lateCharge());
            long in = Math.min(interestLeft, l.interest());
            long pr = Math.min(principalLeft, l.principal());
            lateLeft -= lc;
            interestLeft -= in;
            principalLeft -= pr;
            if (l.kind().equals("NOT_DUE")) {
                // 기한 전에 갚는 회차의 이자는 상계 통지 도달일까지 계산한 이자로 바꾼다.
                jdbc.sql("""
                                UPDATE loan_schedule SET interest = paid_interest + ?, payment = principal + paid_interest + ?
                                 WHERE loan_no = ? AND seq = ?""")
                        .params(l.interest(), l.interest(), payoff.loanNo(), l.seq()).update();
            }
            boolean paid = in == l.interest() && pr == l.principal();
            jdbc.sql("""
                            UPDATE loan_schedule
                               SET paid_interest = paid_interest + ?, paid_principal = paid_principal + ?, status = ?
                             WHERE loan_no = ? AND seq = ?""")
                    .params(in, pr, paid ? "PAID" : "PARTIAL", payoff.loanNo(), l.seq()).update();
            if (lc + in + pr > 0) {
                jdbc.sql("""
                                INSERT INTO loan_repayment (repay_id, loan_no, seq, repay_date, interest, principal,
                                                            late_charge, account_no, deposit_tx_id)
                                VALUES (repayment_seq.NEXTVAL, ?, ?, ?, ?, ?, ?, ?, ?)""")
                        .params(payoff.loanNo(), l.seq(), Date.valueOf(date), in, pr, lc, accountNo, txId).update();
            }
        }
        jdbc.sql("""
                        UPDATE loan_account
                           SET balance = balance - ?, status = CASE WHEN balance - ? = 0 THEN 'CLOSED' ELSE status END
                         WHERE loan_no = ?""")
                .params(principal, principal, payoff.loanNo()).update();
        return new Applied(late, interest, principal);
    }

    private void insertNotice(String loanNo, String type, LocalDate sentDate, LocalDate effectiveDate, String content) {
        jdbc.sql("""
                        INSERT INTO loan_notice (notice_id, loan_no, notice_type, sent_date, effective_date, content)
                        VALUES (notice_seq.NEXTVAL, ?, ?, ?, ?, ?)""")
                .params(loanNo, type, Date.valueOf(sentDate), effectiveDate == null ? null : Date.valueOf(effectiveDate),
                        content)
                .update();
    }

    private LoanInfo loan(String loanNo) {
        return jdbc.sql("SELECT customer_no, status, maturity_date, repay_account_no FROM loan_account WHERE loan_no = ?")
                .param(loanNo).query(LoanInfo.class).optional()
                .orElseThrow(() -> new IllegalArgumentException("대출 없음: " + loanNo));
    }

    private static String refNo(String loanNo) {
        return loanNo + "-SETOFF";
    }
}
