package com.example.inner.info;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** 변경분 적재(7편)에서 거래 한 건을 정보계에 반영한다. 같은 건을 두 번 반영해도 결과가 같다. */
final class TxMerge {
    private TxMerge() {
    }

    /** 원장의 현재 값으로 dw_tx 를 맞춘다. 원장에 행이 없으면 0 을 돌려준다. */
    static int upsertFromCore(Connection info, String txNo) throws SQLException {
        try (PreparedStatement ps = info.prepareStatement("""
                MERGE INTO dw_tx d
                USING (SELECT tx_no, acct_no, biz_dt, tx_type, amount, channel, tx_ts FROM core.tx_hist WHERE tx_no = ?) s
                   ON (d.tx_no = s.tx_no)
                 WHEN MATCHED THEN UPDATE SET d.acct_no = s.acct_no, d.biz_dt = s.biz_dt, d.tx_type = s.tx_type,
                      d.amount = s.amount, d.channel = s.channel, d.tx_ts = s.tx_ts, d.load_ts = SYSTIMESTAMP
                 WHEN NOT MATCHED THEN INSERT (tx_no, acct_no, biz_dt, tx_type, amount, channel, tx_ts)
                      VALUES (s.tx_no, s.acct_no, s.biz_dt, s.tx_type, s.amount, s.channel, s.tx_ts)""")) {
            ps.setString(1, txNo);
            return ps.executeUpdate();
        }
    }

    static int delete(Connection info, String txNo) throws SQLException {
        try (PreparedStatement ps = info.prepareStatement("DELETE FROM dw_tx WHERE tx_no = ?")) {
            ps.setString(1, txNo);
            return ps.executeUpdate();
        }
    }

    static String mark(Connection info, String job) throws SQLException {
        try (PreparedStatement ps = info.prepareStatement("SELECT mark FROM cdc_mark WHERE job_name = ?")) {
            ps.setString(1, job);
            try (var rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    static void saveMark(Connection info, String job, String mark) throws SQLException {
        try (PreparedStatement ps = info.prepareStatement("""
                MERGE INTO cdc_mark m USING (SELECT ? job_name, ? mark FROM dual) s ON (m.job_name = s.job_name)
                 WHEN MATCHED THEN UPDATE SET m.mark = s.mark, m.upd_ts = SYSTIMESTAMP
                 WHEN NOT MATCHED THEN INSERT (job_name, mark) VALUES (s.job_name, s.mark)""")) {
            ps.setString(1, job);
            ps.setString(2, mark);
            ps.executeUpdate();
        }
    }
}
