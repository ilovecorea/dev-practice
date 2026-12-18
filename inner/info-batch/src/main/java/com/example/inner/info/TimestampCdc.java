package com.example.inner.info;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 7편 변경 시각 컬럼 방식. core.tx_hist.upd_ts 가 지난번 기준점보다 늦은 행을 읽어 정보계에 반영한다.
 * 기준점은 info.cdc_mark 의 TS_CDC 행에 적는다. 처음 실행하면 기준점만 정하고 끝난다.
 * 겹침 초를 주면 기준점보다 그만큼 앞에서부터 다시 읽는다.
 */
final class TimestampCdc {
    private static final String JOB = "TS_CDC";

    private TimestampCdc() {
    }

    static void run(int overlapSeconds) throws Exception {
        try (Connection c = Db.info()) {
            LocalDateTime now;
            try (var st = c.createStatement(); var rs = st.executeQuery("SELECT LOCALTIMESTAMP FROM dual")) {
                rs.next();
                now = rs.getTimestamp(1).toLocalDateTime();
            }
            String mark = TxMerge.mark(c, JOB);
            if (mark == null) {
                TxMerge.saveMark(c, JOB, now.toString());
                c.commit();
                System.out.println("기준점을 정했습니다: " + now);
                return;
            }
            LocalDateTime from = LocalDateTime.parse(mark).minusSeconds(overlapSeconds);
            long runId = LoadLog.start(JOB, null, from.toString());
            List<String> keys = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement("""
                    SELECT tx_no, upd_ts FROM core.tx_hist WHERE upd_ts > ? AND upd_ts <= ? ORDER BY upd_ts""")) {
                ps.setTimestamp(1, Timestamp.valueOf(from));
                ps.setTimestamp(2, Timestamp.valueOf(now));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        keys.add(rs.getString(1));
                        System.out.println("  읽음 " + rs.getString(1) + " upd_ts=" + rs.getTimestamp(2).toLocalDateTime());
                    }
                }
            }
            int applied = 0;
            for (String k : keys) {
                applied += TxMerge.upsertFromCore(c, k);
            }
            TxMerge.saveMark(c, JOB, now.toString());
            c.commit();
            System.out.printf("변경 시각 방식: 구간 (%s, %s], 읽은 행 %d, 반영한 행 %d%n", from, now, keys.size(), applied);
            LoadLog.finish(runId, "OK", keys.size(), applied, now.toString(), null);
        }
    }
}
