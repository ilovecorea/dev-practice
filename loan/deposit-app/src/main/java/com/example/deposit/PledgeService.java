package com.example.deposit;

import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 질권 설정과 해제. 질권자인 여신 시스템이 요청한다. */
@Service
public class PledgeService {

    private final JdbcClient jdbc;
    private final AccountService accounts;

    public PledgeService(JdbcClient jdbc, AccountService accounts) {
        this.jdbc = jdbc;
        this.accounts = accounts;
    }

    /** 정기예금에만 설정한다. 계좌 행을 잠근 뒤 확인하므로 같은 계좌에 질권이 동시에 둘 생기지 않는다. */
    @Transactional
    public Pledge create(String accountNo, String loanNo, long amount) {
        Account account = accounts.lock(accountNo);
        if (!account.productType().equals("TIME")) {
            throw new AccountException("NOT_PLEDGEABLE", "입출금이 자유로운 예금에는 질권을 설정할 수 없음: " + accountNo);
        }
        if (accounts.activePledge(accountNo).isPresent()) {
            throw new AccountException("ALREADY_PLEDGED", "이미 질권이 설정된 계좌: " + accountNo);
        }
        if (amount <= 0 || amount > account.balance()) {
            throw new AccountException("INVALID_PLEDGE_AMOUNT", "질권 금액 " + amount + "원, 잔액 " + account.balance() + "원");
        }
        long pledgeId = jdbc.sql("SELECT pledge_seq.NEXTVAL FROM DUAL").query(Long.class).single();
        jdbc.sql("INSERT INTO deposit_pledge (pledge_id, account_no, loan_no, amount) VALUES (?, ?, ?, ?)")
                .params(pledgeId, accountNo, loanNo, amount).update();
        return new Pledge(pledgeId, accountNo, loanNo, amount, "ACTIVE");
    }

    /** 대출을 다 갚았거나 대출 실행을 취소했을 때 질권을 해제한다. */
    @Transactional
    public Pledge release(long pledgeId, String loanNo) {
        Pledge pledge = jdbc.sql("""
                        SELECT pledge_id, account_no, loan_no, amount, status
                          FROM deposit_pledge WHERE pledge_id = ? FOR UPDATE""")
                .param(pledgeId).query(Pledge.class).optional()
                .orElseThrow(() -> new AccountException("PLEDGE_NOT_FOUND", "질권 없음: " + pledgeId));
        // 같은 대출의 해제 요청이 다시 오면 이미 해제한 결과를 돌려준다. 이벤트는 두 번 이상 도착할 수 있다.
        if (pledge.loanNo().equals(loanNo) && pledge.status().equals("RELEASED")) {
            return pledge;
        }
        if (!pledge.loanNo().equals(loanNo) || !pledge.status().equals("ACTIVE")) {
            throw new AccountException("PLEDGE_NOT_ACTIVE", "해제할 수 없는 질권: " + pledgeId + " " + pledge.status());
        }
        jdbc.sql("UPDATE deposit_pledge SET status = 'RELEASED', closed_at = SYSTIMESTAMP WHERE pledge_id = ?")
                .param(pledgeId).update();
        return new Pledge(pledgeId, pledge.accountNo(), loanNo, pledge.amount(), "RELEASED");
    }

    public Optional<Pledge> find(long pledgeId) {
        return jdbc.sql("SELECT pledge_id, account_no, loan_no, amount, status FROM deposit_pledge WHERE pledge_id = ?")
                .param(pledgeId).query(Pledge.class).optional();
    }
}
