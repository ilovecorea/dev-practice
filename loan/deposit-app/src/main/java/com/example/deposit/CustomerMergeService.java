package com.example.deposit;

import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 고객 원장에서 병합한 고객 번호를 계좌 원장에 반영한다. 같은 병합 번호로 다시 불러도 결과가 같다. */
@Service
public class CustomerMergeService {

    public record MergeResult(String fromNo, String toNo, long mergeId, int changed) {
    }

    private final JdbcClient jdbc;

    public CustomerMergeService(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional
    public MergeResult merge(String fromNo, String toNo, long mergeId) {
        List<String> accounts = jdbc.sql("SELECT account_no FROM deposit_account WHERE customer_no = ? FOR UPDATE")
                .param(fromNo).query(String.class).list();
        for (String accountNo : accounts) {
            jdbc.sql("INSERT INTO customer_no_change (merge_id, target_no, old_no, new_no) VALUES (?, ?, ?, ?)")
                    .params(mergeId, accountNo, fromNo, toNo).update();
            jdbc.sql("UPDATE deposit_account SET customer_no = ? WHERE account_no = ?")
                    .params(toNo, accountNo).update();
        }
        int changed = jdbc.sql("SELECT COUNT(*) FROM customer_no_change WHERE merge_id = ?")
                .param(mergeId).query(Integer.class).single();
        return new MergeResult(fromNo, toNo, mergeId, changed);
    }
}
