package com.example.core.common;

import java.util.Map;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.json.JsonMapper;

/** 거래마다 요청과 결과를 tx_log 에 한 행씩 남긴다. */
@Component
public class TxLogWriter {

    private final JdbcClient jdbc;
    private final TransactionTemplate newTx;
    private final JsonMapper json = JsonMapper.builder().build();

    public TxLogWriter(JdbcClient jdbc, PlatformTransactionManager txManager) {
        this.jdbc = jdbc;
        // 호출한 쪽에 트랜잭션이 있어도 새 트랜잭션을 열어 따로 커밋한다.
        this.newTx = new TransactionTemplate(txManager);
        this.newTx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    /** 진행 중인 트랜잭션 안에서 기록한다. 거래가 롤백되면 로그도 함께 롤백된다. */
    public void writeInCurrentTx(TxContext tx, Map<String, Object> body, TxResponse res, long elapsedMs) {
        insert(tx, body, res, elapsedMs);
    }

    /** 새 트랜잭션에서 기록하고 바로 커밋한다. 거래가 롤백되어도 로그는 남는다. */
    public void writeInNewTx(TxContext tx, Map<String, Object> body, TxResponse res, long elapsedMs) {
        newTx.executeWithoutResult(status -> insert(tx, body, res, elapsedMs));
    }

    private void insert(TxContext tx, Map<String, Object> body, TxResponse res, long elapsedMs) {
        jdbc.sql("""
                INSERT INTO tx_log (guid, tx_code, channel, result_code, result_message, request_body, elapsed_ms, started_at, biz_date)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""")
                .params(tx.txId(), tx.txCode(), tx.channel(), res.resultCode(), Masker.maskText(res.resultMessage()),
                        json.writeValueAsString(Masker.mask(body)), elapsedMs, tx.startedAt(), tx.bizDate())
                .update();
    }
}
