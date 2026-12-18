package com.example.inner.info;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDateTime;

/** 9편 정보계 연계 운영. 적재 지연, 원장과 정보계의 컬럼 차이, 정보계에 남은 개인정보를 점검한다. */
final class Operation {

    /** 앞뒤가 숫자가 아닌 13자리(가운데 - 는 있어도 되고 없어도 된다). 앞뒤를 막지 않으면 20자리 거래 번호도 걸린다. */
    private static final String RRN = "(^|[^0-9])[0-9]{6}-?[1-4][0-9]{6}([^0-9]|$)";

    private Operation() {
    }

    /** 작업별 마지막 실행과, 원장 최근 거래와 정보계 최근 거래의 시각 차이를 본다. 기준 초를 넘으면 WARN 을 찍는다. */
    static void lagCheck(int thresholdSeconds) throws SQLException {
        try (Connection c = Db.info()) {
            LocalDateTime now = ts(c, "SELECT LOCALTIMESTAMP FROM dual");
            System.out.printf("점검 시각 %s, 기준 %d초%n", now.withNano(0), thresholdSeconds);
            System.out.printf("%-12s %-8s %-19s %8s %s%n", "JOB", "STATUS", "LAST_TIME", "ELAPSED", "VERDICT");
            try (var st = c.createStatement(); ResultSet rs = st.executeQuery("""
                    SELECT job_name, status, finished_ts, started_ts FROM (
                      SELECT l.*, ROW_NUMBER() OVER (PARTITION BY job_name ORDER BY run_id DESC) rn FROM load_log l)
                     WHERE rn = 1 ORDER BY job_name""")) {
                while (rs.next()) {
                    Timestamp fin = rs.getTimestamp(3);
                    LocalDateTime t = (fin == null ? rs.getTimestamp(4) : fin).toLocalDateTime();
                    long sec = Duration.between(t, now).toSeconds();
                    String status = rs.getString(2);
                    String verdict = "FAILED".equals(status) ? "WARN 실패"
                            : "RUNNING".equals(status) && sec > thresholdSeconds ? "WARN 끝나지 않음"
                            : "OK";
                    System.out.printf("%-12s %-8s %-19s %8d %s%n", rs.getString(1), status, t.withNano(0), sec, verdict);
                }
            }
            LocalDateTime coreLast = ts(c, "SELECT MAX(tx_ts) FROM core.tx_hist");
            LocalDateTime infoLast = ts(c, "SELECT MAX(tx_ts) FROM dw_tx");
            long lag = infoLast == null ? -1 : Duration.between(infoLast, coreLast).toSeconds();
            long behind = count(c, "SELECT COUNT(*) FROM core.tx_hist WHERE tx_ts > (SELECT NVL(MAX(tx_ts), DATE '1900-01-01') FROM dw_tx)");
            System.out.printf("원장 최근 거래 %s, 정보계 최근 거래 %s, 차이 %d초, 아직 넘어오지 않은 거래 %d건 -> %s%n",
                    coreLast.withNano(0), infoLast == null ? "-" : infoLast.withNano(0), lag, behind,
                    lag < 0 || lag > thresholdSeconds ? "WARN 적재 지연" : "OK");
        }
    }

    /** 원장 테이블과 정보계 테이블에서 이름이 같은 컬럼의 타입과 길이를 비교한다. 원장에만 있는 컬럼도 찾는다. */
    static void schemaCheck() throws SQLException {
        String[][] pairs = {{"ACCOUNT", "DW_ACCOUNT"}, {"TX_HIST", "DW_TX"}};
        try (Connection c = Db.info();
             PreparedStatement ps = c.prepareStatement("""
                     SELECT s.column_name, s.data_type, s.data_length, s.data_precision,
                            t.data_type, t.data_length, t.data_precision
                       FROM all_tab_columns s LEFT JOIN all_tab_columns t
                         ON t.owner = 'INFO' AND t.table_name = ? AND t.column_name = s.column_name
                      WHERE s.owner = 'CORE' AND s.table_name = ? ORDER BY s.column_id""")) {
            for (String[] p : pairs) {
                ps.setString(1, p[1]);
                ps.setString(2, p[0]);
                System.out.printf("core.%s -> info.%s%n", p[0].toLowerCase(), p[1].toLowerCase());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String src = type(rs.getString(2), rs.getInt(3), rs.getInt(4));
                        if (rs.getString(5) == null) {
                            System.out.printf("  %-14s %-14s 정보계에 없음%n", rs.getString(1), src);
                            continue;
                        }
                        String dst = type(rs.getString(5), rs.getInt(6), rs.getInt(7));
                        boolean shorter = rs.getInt(6) < rs.getInt(3) || rs.getInt(7) < rs.getInt(4);
                        System.out.printf("  %-14s %-14s %-14s %s%n", rs.getString(1), src, dst,
                                src.equals(dst) ? "같음" : shorter ? "WARN 정보계가 작음" : "다름");
                    }
                }
            }
        }
    }

    /** 정보계 테이블의 문자 컬럼에서 주민등록번호 꼴의 값을 찾는다. */
    static void piiScan() throws SQLException {
        try (Connection c = Db.info();
             var st = c.createStatement();
             ResultSet cols = st.executeQuery("""
                     SELECT table_name, column_name FROM user_tab_columns
                      WHERE data_type IN ('VARCHAR2', 'CHAR') AND table_name LIKE 'DW\\_%' ESCAPE '\\'
                      ORDER BY table_name, column_id""")) {
            int found = 0;
            while (cols.next()) {
                String t = cols.getString(1);
                String col = cols.getString(2);
                long n = count(c, "SELECT COUNT(*) FROM " + t + " WHERE REGEXP_LIKE(" + col + ", '" + RRN + "')");
                if (n > 0) {
                    System.out.printf("  WARN %s.%s 주민등록번호 꼴 %d건%n", t, col, n);
                    found++;
                }
            }
            System.out.println(found == 0 ? "주민등록번호 꼴의 값이 없습니다" : "점검한 컬럼 가운데 " + found + "개에서 찾았습니다");
        }
    }

    private static String type(String t, int len, int prec) {
        return switch (t) {
            case "NUMBER" -> prec == 0 ? "NUMBER" : "NUMBER(" + prec + ")";
            case "VARCHAR2", "CHAR" -> t + "(" + len + ")";
            default -> t;
        };
    }

    private static LocalDateTime ts(Connection c, String sql) throws SQLException {
        try (var st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            Timestamp t = rs.getTimestamp(1);
            return t == null ? null : t.toLocalDateTime();
        }
    }

    private static long count(Connection c, String sql) throws SQLException {
        try (var st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getLong(1);
        }
    }
}
