package com.example.deposit;

import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 상계에 앞선 지급정지와 해제. 여신 시스템이 요청한다. */
@Service
public class HoldService {

    /** 고객의 계좌 목록. 질권이 설정되어 있는지와 효력이 있는 지급정지도 함께 돌려준다. */
    public record CustomerAccount(String accountNo, String productType, long balance, String status,
                                  boolean pledged, Long holdId, String holdRefNo) {
    }

    private final JdbcClient jdbc;
    private final AccountService accounts;

    public HoldService(JdbcClient jdbc, AccountService accounts) {
        this.jdbc = jdbc;
        this.accounts = accounts;
    }

    /** 질권이 설정된 예금은 그 질권의 대출을 위한 담보이므로, 다른 대출의 상계를 위해 지급정지하지 않는다. */
    @Transactional
    public Hold create(String accountNo, String reason, String refNo) {
        accounts.lock(accountNo);
        if (accounts.activePledge(accountNo).isPresent()) {
            throw new AccountException("PLEDGED", "질권이 설정된 예금은 상계 지급정지 대상이 아님: " + accountNo);
        }
        if (accounts.activeHold(accountNo).isPresent()) {
            throw new AccountException("ALREADY_HELD", "이미 지급정지된 계좌: " + accountNo);
        }
        long holdId = jdbc.sql("SELECT hold_seq.NEXTVAL FROM DUAL").query(Long.class).single();
        jdbc.sql("INSERT INTO deposit_hold (hold_id, account_no, reason, ref_no) VALUES (?, ?, ?, ?)")
                .params(holdId, accountNo, reason, refNo).update();
        return new Hold(holdId, accountNo, reason, refNo, "ACTIVE");
    }

    @Transactional
    public Hold release(long holdId) {
        Hold hold = jdbc.sql("SELECT hold_id, account_no, reason, ref_no, status FROM deposit_hold WHERE hold_id = ? FOR UPDATE")
                .param(holdId).query(Hold.class).optional()
                .orElseThrow(() -> new AccountException("HOLD_NOT_FOUND", "지급정지 없음: " + holdId));
        if (!hold.status().equals("ACTIVE")) {
            throw new AccountException("HOLD_NOT_ACTIVE", "해제할 수 없는 지급정지: " + holdId + " " + hold.status());
        }
        jdbc.sql("UPDATE deposit_hold SET status = 'RELEASED', closed_at = SYSTIMESTAMP WHERE hold_id = ?")
                .param(holdId).update();
        return new Hold(holdId, hold.accountNo(), hold.reason(), hold.refNo(), "RELEASED");
    }

    public List<CustomerAccount> customerAccounts(String customerNo) {
        return jdbc.sql("""
                        SELECT a.account_no, a.product_type, a.balance, a.status,
                               CASE WHEN EXISTS (SELECT 1 FROM deposit_pledge p
                                                  WHERE p.account_no = a.account_no AND p.status = 'ACTIVE')
                                    THEN 1 ELSE 0 END AS pledged,
                               h.hold_id, h.ref_no AS hold_ref_no
                          FROM deposit_account a
                          LEFT JOIN deposit_hold h ON h.account_no = a.account_no AND h.status = 'ACTIVE'
                         WHERE a.customer_no = ?
                         ORDER BY a.account_no""")
                .param(customerNo).query(CustomerAccount.class).list();
    }
}
