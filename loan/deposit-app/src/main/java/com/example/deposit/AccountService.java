package com.example.deposit;

import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 계좌 개설, 입금, 출금. 출금은 계좌 행을 잠근 뒤 잔액을 확인한다. */
@Service
public class AccountService {

    /** replayed가 true이면 이미 처리한 요청이라 기록된 결과를 그대로 돌려준 것이다. */
    public record TxResult(long txId, long amount, long balanceAfter, boolean replayed) {
    }

    public record CloseResult(String accountNo, Long txId, long amount, Long pledgeId, boolean replayed) {
    }

    private final JdbcClient jdbc;
    private final CustomerClient customers;
    private final RequestLog requests;

    public AccountService(JdbcClient jdbc, CustomerClient customers, RequestLog requests) {
        this.jdbc = jdbc;
        this.customers = customers;
        this.requests = requests;
    }

    private static TxResult replay(RequestLog.Entry e) {
        return new TxResult(e.txId(), e.amount(), e.balanceAfter(), true);
    }

    public Optional<Account> find(String accountNo) {
        return jdbc.sql("SELECT account_no, customer_no, product_type, balance, status FROM deposit_account WHERE account_no = ?")
                .param(accountNo).query(Account.class).optional();
    }

    @Transactional
    public Account open(String customerNo, String productType, long amount) {
        customers.requireActive(customerNo);
        String accountNo = jdbc.sql("SELECT 'D' || LPAD(account_no_seq.NEXTVAL, 9, '0') FROM DUAL")
                .query(String.class).single();
        jdbc.sql("INSERT INTO deposit_account (account_no, customer_no, product_type, balance) VALUES (?, ?, ?, 0)")
                .params(accountNo, customerNo, productType == null ? "DEMAND" : productType).update();
        if (amount > 0) {
            deposit(accountNo, amount, null);
        }
        return find(accountNo).orElseThrow();
    }

    @Transactional
    public TxResult deposit(String accountNo, long amount, String refNo) {
        Optional<RequestLog.Entry> done = requests.find(refNo, "DEPOSIT", accountNo);
        if (done.isPresent()) {
            return replay(done.get());
        }
        Account account = lock(accountNo);
        TxResult tx = record(account, "DEPOSIT", amount, account.balance() + amount, refNo);
        requests.save(new RequestLog.Entry(refNo, "DEPOSIT", accountNo, tx.txId(), tx.amount(), tx.balanceAfter(), null));
        return tx;
    }

    /** partialAllowed가 true이면 잔액이 모자랄 때 잔액만큼만 출금한다. */
    @Transactional
    public TxResult withdraw(String accountNo, long amount, boolean partialAllowed, Long holdId, String refNo) {
        Optional<RequestLog.Entry> done = requests.find(refNo, "WITHDRAW", accountNo);
        if (done.isPresent()) {
            return replay(done.get());
        }
        Account account = lock(accountNo);
        rejectIfPledged(accountNo, null);
        rejectIfHeld(accountNo, holdId);
        long withdrawn = Math.min(amount, account.balance());
        if (withdrawn == 0 || (withdrawn < amount && !partialAllowed)) {
            throw new AccountException("INSUFFICIENT_BALANCE", "잔액 부족: 잔액 " + account.balance() + "원, 요청 " + amount + "원");
        }
        TxResult tx = record(account, "WITHDRAW", withdrawn, account.balance() - withdrawn, refNo);
        requests.save(new RequestLog.Entry(refNo, "WITHDRAW", accountNo, tx.txId(), tx.amount(), tx.balanceAfter(), null));
        return tx;
    }

    /**
     * 계좌를 해지하고 잔액을 모두 지급한다. 질권이 설정된 계좌는 질권자가 그 질권 번호를 넣어 요청할 때만 해지하고,
     * 이때 질권은 실행(EXECUTED)으로 바뀐다.
     */
    @Transactional
    public CloseResult close(String accountNo, Long pledgeId, Long holdId, String refNo) {
        // 해지한 계좌는 잠글 수 없으므로(ACCOUNT_NOT_ACTIVE) 기록부터 확인한다.
        Optional<RequestLog.Entry> done = requests.find(refNo, "CLOSE", accountNo);
        if (done.isPresent()) {
            RequestLog.Entry e = done.get();
            return new CloseResult(accountNo, e.txId(), e.amount(), e.pledgeId(), true);
        }
        Account account = lock(accountNo);
        rejectIfPledged(accountNo, pledgeId);
        rejectIfHeld(accountNo, holdId);
        Long txId = null;
        if (account.balance() > 0) {
            txId = record(account, "WITHDRAW", account.balance(), 0, refNo).txId();
        }
        jdbc.sql("UPDATE deposit_account SET status = 'CLOSED' WHERE account_no = ?").param(accountNo).update();
        if (pledgeId != null) {
            jdbc.sql("UPDATE deposit_pledge SET status = 'EXECUTED', closed_at = SYSTIMESTAMP WHERE pledge_id = ?")
                    .param(pledgeId).update();
        }
        if (holdId != null) {
            jdbc.sql("UPDATE deposit_hold SET status = 'EXECUTED', closed_at = SYSTIMESTAMP WHERE hold_id = ?")
                    .param(holdId).update();
        }
        requests.save(new RequestLog.Entry(refNo, "CLOSE", accountNo, txId, account.balance(), 0, pledgeId));
        return new CloseResult(accountNo, txId, account.balance(), pledgeId, false);
    }

    /**
     * 보상 거래. 출금 거래를 같은 금액의 취소(CANCEL) 거래로 되돌린다. 원거래에는 취소 거래 번호를 남겨 두 번 취소하지 않게 한다.
     */
    @Transactional
    public TxResult cancel(long txId, String refNo) {
        record Original(String accountNo, String txType, long amount, Long cancelTxId) {
        }
        Original org = jdbc.sql("SELECT account_no, tx_type, amount, cancel_tx_id FROM deposit_tx WHERE tx_id = ?")
                .param(txId).query(Original.class).optional()
                .orElseThrow(() -> new AccountException("TX_NOT_FOUND", "거래 없음: " + txId));
        Optional<RequestLog.Entry> done = requests.find(refNo, "CANCEL", org.accountNo());
        if (done.isPresent()) {
            return replay(done.get());
        }
        Account account = lock(org.accountNo());
        if (!org.txType().equals("WITHDRAW")) {
            throw new AccountException("NOT_CANCELABLE", "출금 거래만 취소할 수 있음: " + txId + " " + org.txType());
        }
        Long canceled = jdbc.sql("SELECT cancel_tx_id FROM deposit_tx WHERE tx_id = ? FOR UPDATE").param(txId)
                .query(Long.class).optional().orElse(null);
        if (canceled != null) {
            throw new AccountException("ALREADY_CANCELED", "이미 취소된 거래: " + txId + " (취소 거래 " + canceled + ")");
        }
        TxResult tx = record(account, "CANCEL", org.amount(), account.balance() + org.amount(), refNo);
        jdbc.sql("UPDATE deposit_tx SET cancel_tx_id = ? WHERE tx_id = ?").params(tx.txId(), txId).update();
        requests.save(new RequestLog.Entry(refNo, "CANCEL", org.accountNo(), tx.txId(), tx.amount(), tx.balanceAfter(), null));
        return tx;
    }

    /** 설정 중인 질권이 있으면 지급을 거부한다. 질권자가 보낸 질권 번호와 같으면 통과시킨다. */
    private void rejectIfPledged(String accountNo, Long pledgeId) {
        Optional<Pledge> pledge = activePledge(accountNo);
        if (pledgeId != null && (pledge.isEmpty() || pledge.get().pledgeId() != pledgeId)) {
            throw new AccountException("PLEDGE_NOT_ACTIVE", "설정 중인 질권이 아님: " + pledgeId);
        }
        if (pledge.isPresent() && pledgeId == null) {
            throw new AccountException("PLEDGED", "질권이 설정된 계좌라 지급할 수 없음: " + accountNo
                    + " (질권 " + pledge.get().pledgeId() + ", 대출 " + pledge.get().loanNo() + ")");
        }
    }

    /** 효력이 있는 지급정지가 있으면 지급을 거부한다. 상계하는 여신 시스템이 보낸 지급정지 번호와 같으면 통과시킨다. */
    private void rejectIfHeld(String accountNo, Long holdId) {
        Optional<Hold> hold = activeHold(accountNo);
        if (holdId != null && (hold.isEmpty() || hold.get().holdId() != holdId)) {
            throw new AccountException("HOLD_NOT_ACTIVE", "효력이 있는 지급정지가 아님: " + holdId);
        }
        if (hold.isPresent() && holdId == null) {
            throw new AccountException("HELD", "지급정지된 계좌라 지급할 수 없음: " + accountNo
                    + " (지급정지 " + hold.get().holdId() + ", " + hold.get().refNo() + ")");
        }
    }

    Optional<Hold> activeHold(String accountNo) {
        return jdbc.sql("""
                        SELECT hold_id, account_no, reason, ref_no, status
                          FROM deposit_hold WHERE account_no = ? AND status = 'ACTIVE'""")
                .param(accountNo).query(Hold.class).optional();
    }

    Optional<Pledge> activePledge(String accountNo) {
        return jdbc.sql("""
                        SELECT pledge_id, account_no, loan_no, amount, status
                          FROM deposit_pledge WHERE account_no = ? AND status = 'ACTIVE'""")
                .param(accountNo).query(Pledge.class).optional();
    }

    Account lock(String accountNo) {
        Account account = jdbc.sql("""
                        SELECT account_no, customer_no, product_type, balance, status
                          FROM deposit_account WHERE account_no = ? FOR UPDATE""")
                .param(accountNo).query(Account.class).optional()
                .orElseThrow(() -> new AccountException("ACCOUNT_NOT_FOUND", "계좌 없음: " + accountNo));
        if (!account.status().equals("ACTIVE")) {
            throw new AccountException("ACCOUNT_NOT_ACTIVE", "거래할 수 없는 계좌: " + accountNo);
        }
        return account;
    }

    private TxResult record(Account account, String type, long amount, long balanceAfter, String refNo) {
        if (amount <= 0) {
            throw new AccountException("INVALID_AMOUNT", "금액은 0원보다 커야 합니다");
        }
        jdbc.sql("UPDATE deposit_account SET balance = ? WHERE account_no = ?")
                .params(balanceAfter, account.accountNo()).update();
        long txId = jdbc.sql("SELECT deposit_tx_seq.NEXTVAL FROM DUAL").query(Long.class).single();
        jdbc.sql("""
                        INSERT INTO deposit_tx (tx_id, account_no, tx_type, amount, balance_after, ref_no)
                        VALUES (?, ?, ?, ?, ?, ?)""")
                .params(txId, account.accountNo(), type, amount, balanceAfter, refNo).update();
        return new TxResult(txId, amount, balanceAfter, false);
    }
}
