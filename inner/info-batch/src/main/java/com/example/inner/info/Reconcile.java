package com.example.inner.info;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 8편 정보계 데이터 대조. 영업일 하나를 두고 원장과 정보계의 건수, 금액을 비교하고 결과를 info.recon_result 에 남긴다.
 * 맞지 않으면 원장에만 있는 거래와 정보계에만 있는 거래를 거래 번호로 찾는다.
 */
final class Reconcile {

    private Reconcile() {
    }

    static void run(String bizDt) throws SQLException {
        try (Connection c = Db.info()) {
            List<long[]> rows = new ArrayList<>();
            List<String> items = new ArrayList<>();
            check(c, items, rows, "TX_COUNT",
                    "SELECT COUNT(*) FROM core.tx_hist WHERE biz_dt = ?", "SELECT COUNT(*) FROM dw_tx WHERE biz_dt = ?", bizDt);
            check(c, items, rows, "TX_AMOUNT",
                    "SELECT NVL(SUM(amount), 0) FROM core.tx_hist WHERE biz_dt = ?", "SELECT NVL(SUM(amount), 0) FROM dw_tx WHERE biz_dt = ?", bizDt);
            if (exists(c, "SELECT COUNT(*) FROM dw_account WHERE base_dt = ?", bizDt)) {
                check(c, items, rows, "ACCOUNT_COUNT",
                        "SELECT COUNT(*) FROM core.account WHERE ? IS NOT NULL", "SELECT COUNT(*) FROM dw_account WHERE base_dt = ?", bizDt);
                // 원장의 잔액은 지금 잔액이다. 기준일 뒤에 생긴 거래를 되돌려 기준일 마감 잔액으로 바꾼 뒤 비교한다.
                check(c, items, rows, "BALANCE_SUM", """
                        SELECT (SELECT NVL(SUM(balance), 0) FROM core.account)
                             - (SELECT NVL(SUM(CASE WHEN tx_type IN ('DEP', 'TRF_IN') THEN amount ELSE -amount END), 0)
                                  FROM core.tx_hist WHERE biz_dt > ?) FROM dual""",
                        "SELECT NVL(SUM(balance), 0) FROM dw_account WHERE base_dt = ?", bizDt);
            }
            System.out.printf("대조 영업일 %s%n%-14s %15s %15s %10s %s%n", bizDt, "ITEM", "CORE", "INFO", "DIFF", "RESULT");
            try (PreparedStatement ins = c.prepareStatement(
                    "INSERT INTO recon_result (base_dt, item, core_value, info_value, diff, result) VALUES (?, ?, ?, ?, ?, ?)")) {
                for (int i = 0; i < items.size(); i++) {
                    long[] v = rows.get(i);
                    String result = v[0] == v[1] ? "OK" : "DIFF";
                    System.out.printf("%-14s %,15d %,15d %,10d %s%n", items.get(i), v[0], v[1], v[0] - v[1], result);
                    ins.setString(1, bizDt);
                    ins.setString(2, items.get(i));
                    ins.setLong(3, v[0]);
                    ins.setLong(4, v[1]);
                    ins.setLong(5, v[0] - v[1]);
                    ins.setString(6, result);
                    ins.addBatch();
                }
                ins.executeBatch();
            }
            c.commit();
            list(c, "원장에만 있는 거래", """
                    SELECT tx_no, tx_type, amount FROM core.tx_hist WHERE biz_dt = ?
                    MINUS SELECT tx_no, tx_type, amount FROM dw_tx WHERE biz_dt = ? ORDER BY 1""", bizDt);
            list(c, "정보계에만 있는 거래", """
                    SELECT tx_no, tx_type, amount FROM dw_tx WHERE biz_dt = ?
                    MINUS SELECT tx_no, tx_type, amount FROM core.tx_hist WHERE biz_dt = ? ORDER BY 1""", bizDt);
        }
    }

    /** 원장에만 있는 거래를 다시 넣고, 정보계에만 있는 거래를 지운다. 금액이 다른 거래는 원장 값으로 고친다. */
    static void resend(String bizDt) throws SQLException {
        long runId = LoadLog.start("TX_RESEND", bizDt, null);
        try (Connection c = Db.info()) {
            int fixed;
            try (PreparedStatement ps = c.prepareStatement("""
                    MERGE INTO dw_tx d
                    USING (SELECT tx_no, acct_no, biz_dt, tx_type, amount, channel, tx_ts FROM core.tx_hist
                            WHERE biz_dt = ?
                           MINUS
                           SELECT tx_no, acct_no, biz_dt, tx_type, amount, channel, tx_ts FROM dw_tx WHERE biz_dt = ?) s
                       ON (d.tx_no = s.tx_no)
                     WHEN MATCHED THEN UPDATE SET d.amount = s.amount, d.tx_type = s.tx_type, d.acct_no = s.acct_no,
                          d.channel = s.channel, d.tx_ts = s.tx_ts, d.load_ts = SYSTIMESTAMP
                     WHEN NOT MATCHED THEN INSERT (tx_no, acct_no, biz_dt, tx_type, amount, channel, tx_ts)
                          VALUES (s.tx_no, s.acct_no, s.biz_dt, s.tx_type, s.amount, s.channel, s.tx_ts)""")) {
                ps.setString(1, bizDt);
                ps.setString(2, bizDt);
                fixed = ps.executeUpdate();
            }
            int removed;
            try (PreparedStatement ps = c.prepareStatement("""
                    DELETE FROM dw_tx d WHERE d.biz_dt = ?
                       AND NOT EXISTS (SELECT 1 FROM core.tx_hist h WHERE h.tx_no = d.tx_no)""")) {
                ps.setString(1, bizDt);
                removed = ps.executeUpdate();
            }
            c.commit();
            System.out.printf("재전송 영업일 %s: 넣거나 고친 행 %d, 지운 행 %d%n", bizDt, fixed, removed);
            LoadLog.finish(runId, "OK", fixed + removed, fixed + removed, null, null);
        }
    }

    private static void check(Connection c, List<String> items, List<long[]> rows, String item, String coreSql, String infoSql,
                              String bizDt) throws SQLException {
        items.add(item);
        rows.add(new long[] {value(c, coreSql, bizDt), value(c, infoSql, bizDt)});
    }

    private static long value(Connection c, String sql, String bizDt) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, bizDt);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    private static boolean exists(Connection c, String sql, String bizDt) throws SQLException {
        return value(c, sql, bizDt) > 0;
    }

    private static void list(Connection c, String title, String sql, String bizDt) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, bizDt);
            ps.setString(2, bizDt);
            try (ResultSet rs = ps.executeQuery()) {
                int n = 0;
                while (rs.next()) {
                    if (n++ == 0) {
                        System.out.println(title + ":");
                    }
                    System.out.printf("  %s %-7s %,d%n", rs.getString(1), rs.getString(2), rs.getLong(3));
                }
            }
        }
    }
}
