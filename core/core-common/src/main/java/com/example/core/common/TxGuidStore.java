package com.example.core.common;

import java.util.Optional;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/** 처리한 거래 고유번호와 그 응답을 기록한다. */
@Component
public class TxGuidStore {

    /** 이미 기록된 거래 고유번호의 거래 코드, 결과 코드, 응답 본문. */
    public record Done(String txCode, String resultCode, Object body) {
    }

    private final JdbcClient jdbc;
    private final JsonMapper json = JsonMapper.builder().build();

    public TxGuidStore(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * 거래 고유번호를 먼저 기록해 선점한다. 같은 번호가 이미 있으면 false.
     * 같은 번호를 다른 트랜잭션이 기록하고 아직 커밋하지 않았으면, 그 트랜잭션이 끝날 때까지 기다린다.
     */
    public boolean claim(String guid, String txCode) {
        try {
            jdbc.sql("INSERT INTO tx_guid (guid, tx_code, result_code) VALUES (?, ?, 'PROC')")
                    .params(guid, txCode)
                    .update();
            return true;
        } catch (DuplicateKeyException e) {
            return false;
        }
    }

    /** 처리를 마친 응답을 기록한다. 거래와 같은 트랜잭션에서 실행해 함께 커밋된다. */
    public void complete(String guid, String resultCode, Object body) {
        jdbc.sql("UPDATE tx_guid SET result_code = ?, response_body = ? WHERE guid = ?")
                .params(resultCode, json.writeValueAsString(body), guid)
                .update();
    }

    /** 처리한 거래를 취소했다고 표시한다. 이후 같은 번호의 재전송에는 취소 결과를 돌려준다. */
    public void markCancelled(String guid) {
        jdbc.sql("UPDATE tx_guid SET result_code = 'CNCL' WHERE guid = ?").param(guid).update();
    }

    /** 아직 도착하지 않은 거래를 취소한다. 번호를 취소 상태로 먼저 기록해, 늦게 온 원거래를 처리하지 않게 한다. */
    public boolean claimCancelled(String guid, String txCode) {
        try {
            jdbc.sql("INSERT INTO tx_guid (guid, tx_code, result_code) VALUES (?, ?, 'CNCL')")
                    .params(guid, txCode)
                    .update();
            return true;
        } catch (DuplicateKeyException e) {
            return false;
        }
    }

    public Optional<Done> find(String guid) {
        return jdbc.sql("SELECT tx_code, result_code, response_body FROM tx_guid WHERE guid = ?")
                .param(guid)
                .query((rs, n) -> new Done(rs.getString(1), rs.getString(2),
                        rs.getString(3) == null ? null : json.readValue(rs.getString(3), Object.class)))
                .optional();
    }
}
