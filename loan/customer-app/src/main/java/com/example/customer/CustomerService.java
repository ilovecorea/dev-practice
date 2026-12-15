package com.example.customer;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

/** 공통 고객 원장. 통합 전 고객 적재, 조회, 병합을 맡는다. */
@Service
public class CustomerService {

    private static final Logger log = LoggerFactory.getLogger(CustomerService.class);

    public record LoadResult(int read, int created, int linked, List<String> conflicts) {
    }

    public record MergeResult(long mergeId, String fromNo, String toNo, String status, int depositCount, int loanCount) {
    }

    record Source(String sourceSystem, String customerNo, String customerName, LocalDate birthDate,
                  String realNameNo, String phone, String address, LocalDate registeredAt) {
    }

    private final JdbcClient jdbc;
    private final RealNameNo rn;
    private final SystemClient systems;
    private final TransactionTemplate tx;

    public CustomerService(JdbcClient jdbc, RealNameNo rn, SystemClient systems, TransactionTemplate tx) {
        this.jdbc = jdbc;
        this.rn = rn;
        this.systems = systems;
        this.tx = tx;
    }

    /** 적재 테이블의 고객을 원장에 옮긴다. 같은 번호가 두 시스템에 있으면 한 행만 만든다. */
    @Transactional
    public LoadResult load() {
        List<Source> rows = jdbc.sql("""
                        SELECT source_system, customer_no, customer_name, birth_date, real_name_no,
                               phone, address, registered_at
                          FROM customer_load ORDER BY registered_at, source_system""")
                .query(Source.class).list();
        int created = 0;
        int linked = 0;
        List<String> conflicts = new ArrayList<>();
        for (Source s : rows) {
            String hash = rn.hash(s.realNameNo());
            Optional<String> existing = jdbc.sql("SELECT rn_hash FROM customer WHERE customer_no = ?")
                    .param(s.customerNo()).query(String.class).optional();
            if (existing.isEmpty()) {
                jdbc.sql("""
                                INSERT INTO customer (customer_no, customer_name, birth_date, rn_enc, rn_hash, rn_masked,
                                                      phone, address, registered_at)
                                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""")
                        .params(s.customerNo(), s.customerName(), Date.valueOf(s.birthDate()), rn.encrypt(s.realNameNo()),
                                hash, rn.mask(s.realNameNo()), s.phone(), s.address(), Date.valueOf(s.registeredAt()))
                        .update();
                created++;
            } else if (existing.get().equals(hash)) {
                linked++;
            } else {
                conflicts.add(s.sourceSystem() + " " + s.customerNo() + ": 같은 번호에 다른 실명번호");
            }
        }
        // 실명번호 평문이 남지 않게 적재 테이블을 비운다.
        jdbc.sql("DELETE FROM customer_load").update();
        log.info("고객 적재: 읽음 {}, 등록 {}, 연결 {}, 충돌 {}", rows.size(), created, linked, conflicts.size());
        return new LoadResult(rows.size(), created, linked, conflicts);
    }

    public Customer find(String customerNo) {
        return jdbc.sql("""
                        SELECT customer_no, customer_name, birth_date, rn_masked, phone, address, status, merged_into
                          FROM customer WHERE customer_no = ?""")
                .param(customerNo).query(Customer.class).optional()
                .orElseThrow(() -> new CustomerException("CUSTOMER_NOT_FOUND", "고객 없음: " + customerNo));
    }

    /**
     * fromNo 고객을 toNo 고객으로 병합한다. 수신, 여신, 고객 원장의 순서로 반영하고 단계마다 상태를 남긴다.
     * 중간에 실패하면 같은 요청을 다시 보내 남은 단계부터 이어서 처리한다.
     */
    public MergeResult merge(String fromNo, String toNo, String reason) {
        long mergeId = tx.execute(status -> prepare(fromNo, toNo, reason));
        String step = jdbc.sql("SELECT status FROM customer_merge WHERE merge_id = ?")
                .param(mergeId).query(String.class).single();
        if ("REQUESTED".equals(step)) {
            SystemClient.MergeResult d = systems.mergeDeposit(fromNo, toNo, mergeId);
            jdbc.sql("UPDATE customer_merge SET status = 'DEPOSIT_DONE', deposit_count = ? WHERE merge_id = ?")
                    .params(d.changed(), mergeId).update();
            log.info("병합 {}: 수신 계좌 {}건 고객 번호 변경", mergeId, d.changed());
        }
        SystemClient.MergeResult l = systems.mergeLoan(fromNo, toNo, mergeId);
        log.info("병합 {}: 여신 대출 {}건 고객 번호 변경", mergeId, l.changed());
        tx.executeWithoutResult(status -> finish(mergeId, fromNo, toNo, l.changed()));
        return jdbc.sql("""
                        SELECT merge_id, from_no, to_no, status, deposit_count, loan_count
                          FROM customer_merge WHERE merge_id = ?""")
                .param(mergeId).query(MergeResult.class).single();
    }

    /** 병합 조건을 확인하고 병합 요청을 기록한다. 끝나지 않은 요청이 있으면 그 번호를 돌려준다. */
    private long prepare(String fromNo, String toNo, String reason) {
        Optional<Long> open = jdbc.sql("""
                        SELECT merge_id FROM customer_merge
                         WHERE from_no = ? AND to_no = ? AND status <> 'DONE'""")
                .params(fromNo, toNo).query(Long.class).optional();
        if (open.isPresent()) {
            log.info("병합 {}: 끝나지 않은 요청을 이어서 처리", open.get());
            return open.get();
        }
        if (fromNo.equals(toNo)) {
            throw new CustomerException("SAME_CUSTOMER", "같은 고객 번호");
        }
        Row from = lock(fromNo);
        Row to = lock(toNo);
        if (!"ACTIVE".equals(from.status()) || !"ACTIVE".equals(to.status())) {
            throw new CustomerException("NOT_ACTIVE", "병합할 수 없는 상태: " + fromNo + " " + from.status()
                    + ", " + toNo + " " + to.status());
        }
        if (!from.rnHash().equals(to.rnHash())) {
            throw new CustomerException("REAL_NAME_MISMATCH", "실명번호가 다른 고객: " + fromNo + ", " + toNo);
        }
        long mergeId = jdbc.sql("SELECT customer_merge_seq.NEXTVAL FROM DUAL").query(Long.class).single();
        jdbc.sql("INSERT INTO customer_merge (merge_id, from_no, to_no, reason) VALUES (?, ?, ?, ?)")
                .params(mergeId, fromNo, toNo, reason).update();
        return mergeId;
    }

    record Row(String customerNo, String rnHash, String phone, String address, String status, LocalDate registeredAt) {
    }

    private Row lock(String customerNo) {
        return jdbc.sql("""
                        SELECT customer_no, rn_hash, phone, address, status, registered_at
                          FROM customer WHERE customer_no = ? FOR UPDATE""")
                .param(customerNo).query(Row.class).optional()
                .orElseThrow(() -> new CustomerException("CUSTOMER_NOT_FOUND", "고객 없음: " + customerNo));
    }

    /** 고객 원장을 바꾼다. 나중에 등록한 고객의 연락처가 최신이므로 남는 고객에 옮긴다. */
    private void finish(long mergeId, String fromNo, String toNo, int loanCount) {
        Row from = lock(fromNo);
        Row to = lock(toNo);
        String reason = "병합 " + mergeId;
        if (from.registeredAt().isAfter(to.registeredAt())) {
            change(toNo, "PHONE", to.phone(), from.phone(), reason);
            change(toNo, "ADDRESS", to.address(), from.address(), reason);
            jdbc.sql("UPDATE customer SET phone = ?, address = ?, updated_at = SYSTIMESTAMP WHERE customer_no = ?")
                    .params(from.phone(), from.address(), toNo).update();
        }
        change(fromNo, "STATUS", from.status(), "MERGED", reason);
        jdbc.sql("UPDATE customer SET status = 'MERGED', merged_into = ?, updated_at = SYSTIMESTAMP WHERE customer_no = ?")
                .params(toNo, fromNo).update();
        jdbc.sql("UPDATE customer_merge SET status = 'DONE', loan_count = ?, done_at = SYSTIMESTAMP WHERE merge_id = ?")
                .params(loanCount, mergeId).update();
    }

    private void change(String customerNo, String field, String oldValue, String newValue, String reason) {
        if (Objects.equals(oldValue, newValue)) {
            return;
        }
        jdbc.sql("""
                        INSERT INTO customer_change (change_id, customer_no, field_name, old_value, new_value, reason)
                        VALUES (customer_change_seq.NEXTVAL, ?, ?, ?, ?, ?)""")
                .params(customerNo, field, oldValue, newValue, reason).update();
    }
}
