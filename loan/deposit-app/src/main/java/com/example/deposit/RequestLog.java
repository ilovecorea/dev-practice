package com.example.deposit;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/** 참조 번호별 처리 결과 기록. 같은 요청이 다시 오면 기록된 결과를 돌려주고, 여신 시스템의 결과 확인에도 쓴다. */
@Component
public class RequestLog {

    public record Entry(String refNo, String reqType, String accountNo, Long txId, long amount, long balanceAfter,
                        Long pledgeId) {
    }

    private final JdbcClient jdbc;

    public RequestLog(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Entry> find(String refNo, String reqType, String accountNo) {
        if (refNo == null) {
            return Optional.empty();
        }
        return jdbc.sql("""
                        SELECT ref_no, req_type, account_no, tx_id, amount, balance_after, pledge_id
                          FROM deposit_request WHERE ref_no = ? AND req_type = ? AND account_no = ?""")
                .params(refNo, reqType, accountNo).query(Entry.class).optional();
    }

    public List<Entry> findAll(String refNo) {
        return jdbc.sql("""
                        SELECT ref_no, req_type, account_no, tx_id, amount, balance_after, pledge_id
                          FROM deposit_request WHERE ref_no = ? ORDER BY created_at""")
                .param(refNo).query(Entry.class).list();
    }

    /** 거래와 같은 트랜잭션 안에서 기록한다. 같은 요청이 동시에 들어오면 기본 키 위반으로 한쪽이 롤백된다. */
    public void save(Entry e) {
        if (e.refNo() == null) {
            return;
        }
        jdbc.sql("""
                        INSERT INTO deposit_request (ref_no, req_type, account_no, tx_id, amount, balance_after, pledge_id)
                        VALUES (?, ?, ?, ?, ?, ?, ?)""")
                .params(e.refNo(), e.reqType(), e.accountNo(), e.txId(), e.amount(), e.balanceAfter(), e.pledgeId())
                .update();
    }
}
