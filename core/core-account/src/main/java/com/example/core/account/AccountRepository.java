package com.example.core.account;

import com.example.core.common.TxContext;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class AccountRepository {

    private final JdbcClient jdbc;

    public AccountRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Account> findByAccountNo(String accountNo) {
        return jdbc.sql("SELECT account_no, holder_name, balance FROM account WHERE account_no = ?")
                .param(accountNo)
                .query(Account.class)
                .optional();
    }

    /** 계좌 행을 잠그고 읽는다. 다른 거래가 잠갔으면 3초까지 기다린다. */
    public Optional<Account> findForUpdate(String accountNo) {
        return jdbc.sql("SELECT account_no, holder_name, balance FROM account WHERE account_no = ? FOR UPDATE WAIT 3")
                .param(accountNo)
                .query(Account.class)
                .optional();
    }

    /** 거래 고유번호로 거래 내역을 찾는다. 망 취소에서 원거래를 되돌릴 때 쓴다. */
    public java.util.List<TxHistory> findHistoryByGuid(String guid) {
        return jdbc.sql("SELECT account_no, dc_type, amount FROM tx_history WHERE guid = ? ORDER BY history_id")
                .param(guid)
                .query(TxHistory.class)
                .list();
    }

    public void insertAccount(String accountNo, String holderName) {
        jdbc.sql("INSERT INTO account (account_no, holder_name) VALUES (?, ?)")
                .params(accountNo, holderName)
                .update();
    }

    public long sumBalance() {
        return jdbc.sql("SELECT NVL(SUM(balance), 0) FROM account").query(Long.class).single();
    }

    public void updateBalance(String accountNo, long balance) {
        jdbc.sql("UPDATE account SET balance = ?, updated_at = SYSDATE WHERE account_no = ?")
                .param(balance)
                .param(accountNo)
                .update();
    }

    public void insertHistory(TxContext tx, String accountNo, String dcType,
                              long amount, long balanceAfter, String memo) {
        jdbc.sql("""
                INSERT INTO tx_history (guid, tx_code, account_no, dc_type, amount, balance_after, memo, biz_date)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)""")
                .params(tx.txId(), tx.txCode(), accountNo, dcType, amount, balanceAfter, memo, tx.bizDate())
                .update();
    }
}
