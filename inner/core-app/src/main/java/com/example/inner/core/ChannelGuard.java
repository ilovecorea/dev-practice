package com.example.inner.core;

import java.time.Clock;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * 채널별 거래 통제(4편). 통제 기준은 코드에 적지 않고 CHANNEL_CTRL, ONLINE_STATUS 테이블에서 읽는다.
 * 이체 같은 금전 거래에만 적용하고, 조회 거래에는 적용하지 않는다.
 */
@Component
public class ChannelGuard {

    private final JdbcClient db;
    private final Clock clock;

    public ChannelGuard(JdbcClient db, Clock clock) {
        this.db = db;
        this.clock = clock;
    }

    /** 이체를 처리하기 전에 부른다. 출금 계좌의 잠금을 잡은 뒤에 불러야 1일 한도 합계가 정확하다. */
    public void checkTransfer(String channel, String fromAcct, long amount, String bizDt) {
        String status = db.sql("SELECT status FROM online_status WHERE id = 1").query(String.class).single();
        if (!"OPEN".equals(status)) {
            throw new BizException(ErrorCode.E204, status);
        }
        Map<String, Object> ctrl = db.sql("""
                SELECT per_tx_limit, daily_limit, open_time, close_time, use_yn
                  FROM channel_ctrl WHERE channel = ?""").param(channel).query().listOfRows()
                .stream().findFirst().orElseThrow(() -> new BizException(ErrorCode.E205, channel));
        if (!"Y".equals(ctrl.get("USE_YN"))) {
            throw new BizException(ErrorCode.E205, channel);
        }
        String now = LocalTime.now(clock).format(DateTimeFormatter.ofPattern("HHmm"));
        if (now.compareTo((String) ctrl.get("OPEN_TIME")) < 0 || now.compareTo((String) ctrl.get("CLOSE_TIME")) >= 0) {
            throw new BizException(ErrorCode.E201, channel + " " + ctrl.get("OPEN_TIME") + "~" + ctrl.get("CLOSE_TIME") + ", 요청 " + now);
        }
        long perTx = ((Number) ctrl.get("PER_TX_LIMIT")).longValue();
        if (amount > perTx) {
            throw new BizException(ErrorCode.E202, "한도 " + perTx);
        }
        long used = db.sql("""
                SELECT NVL(SUM(amount), 0) FROM tx_hist
                 WHERE acct_no = ? AND biz_dt = ? AND channel = ? AND tx_type = 'TRF_OUT'""")
                .params(fromAcct, bizDt, channel).query(Long.class).single();
        long daily = ((Number) ctrl.get("DAILY_LIMIT")).longValue();
        if (used + amount > daily) {
            throw new BizException(ErrorCode.E203, "한도 " + daily + ", 오늘 사용 " + used);
        }
    }
}
