package com.example.loanapp;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.RestClientException;

/**
 * 아웃박스. 수신 시스템에 보낼 요청을 여신 원장과 같은 트랜잭션으로 loan_outbox 에 기록하고,
 * relay 가 나중에 보낸다. 보내지 못한 이벤트는 NEW로 남아 다음 relay 때 다시 보낸다.
 */
@Service
public class OutboxService {

    public record Event(long eventId, String eventType, String loanNo, String payload) {
    }

    public record Sent(long eventId, String eventType, String status, String message) {
    }

    private final JdbcClient jdbc;
    private final DepositClient deposit;
    private final TransactionTemplate tx;

    public OutboxService(JdbcClient jdbc, DepositClient deposit, PlatformTransactionManager txManager) {
        this.jdbc = jdbc;
        this.deposit = deposit;
        this.tx = new TransactionTemplate(txManager);
    }

    /** 호출한 쪽의 트랜잭션 안에서 기록한다. 원장 변경이 롤백되면 이벤트도 함께 롤백된다. */
    public long add(String eventType, String loanNo, Map<String, String> payload) {
        long eventId = jdbc.sql("SELECT outbox_seq.NEXTVAL FROM DUAL").query(Long.class).single();
        StringBuilder sb = new StringBuilder();
        payload.forEach((k, v) -> sb.append(sb.isEmpty() ? "" : ";").append(k).append('=').append(v));
        jdbc.sql("INSERT INTO loan_outbox (event_id, event_type, loan_no, payload) VALUES (?, ?, ?, ?)")
                .params(eventId, eventType, loanNo, sb.toString()).update();
        return eventId;
    }

    public List<Sent> relay() {
        List<Event> events = jdbc.sql("""
                        SELECT event_id, event_type, loan_no, payload
                          FROM loan_outbox WHERE status = 'NEW' ORDER BY event_id""")
                .query(Event.class).list();
        List<Sent> results = new ArrayList<>();
        for (Event e : events) {
            try {
                String message = send(e);
                results.add(new Sent(e.eventId(), e.eventType(), "SENT", message));
            } catch (RestClientException ex) {
                String error = ex.getMostSpecificCause().toString();
                jdbc.sql("UPDATE loan_outbox SET attempts = attempts + 1, last_error = SUBSTR(?, 1, 200) WHERE event_id = ?")
                        .params(error, e.eventId()).update();
                results.add(new Sent(e.eventId(), e.eventType(), "NEW", error));
            }
        }
        return results;
    }

    private String send(Event e) {
        Map<String, String> p = parse(e.payload());
        String message;
        switch (e.eventType()) {
            case "PLEDGE_RELEASE" -> {
                DepositClient.Pledge pledge = deposit.releasePledge(Long.parseLong(p.get("pledgeId")), e.loanNo());
                message = "pledge " + pledge.pledgeId() + " " + pledge.status();
            }
            case "SURPLUS_DEPOSIT" -> {
                DepositClient.TxResult t = deposit.deposit(p.get("accountNo"), Long.parseLong(p.get("amount")),
                        p.get("refNo"));
                message = "deposit tx " + t.txId() + (t.replayed() ? " (replayed)" : "");
            }
            default -> throw new IllegalStateException("모르는 이벤트: " + e.eventType());
        }
        // 보낸 뒤의 여신 쪽 변경은 한 트랜잭션으로 묶는다.
        tx.executeWithoutResult(status -> {
            jdbc.sql("UPDATE loan_outbox SET status = 'SENT', attempts = attempts + 1, sent_at = SYSTIMESTAMP WHERE event_id = ?")
                    .param(e.eventId()).update();
            if (e.eventType().equals("PLEDGE_RELEASE")) {
                jdbc.sql("UPDATE loan_collateral SET status = 'RELEASED', closed_at = SYSTIMESTAMP WHERE loan_no = ? AND status = 'RELEASING'")
                        .param(e.loanNo()).update();
            }
        });
        return message;
    }

    private static Map<String, String> parse(String payload) {
        Map<String, String> map = new LinkedHashMap<>();
        for (String kv : payload.split(";")) {
            String[] pair = kv.split("=", 2);
            map.put(pair[0], pair[1]);
        }
        return map;
    }
}
