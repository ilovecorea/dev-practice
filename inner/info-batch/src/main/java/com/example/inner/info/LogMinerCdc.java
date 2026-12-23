package com.example.inner.info;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 7편 리두 로그 방식. LogMiner 로 리두 로그에서 core.tx_hist 의 INSERT, UPDATE, DELETE 를 읽어 정보계에 반영한다.
 * 로그에서는 바뀐 행의 키(tx_no)와 작업 종류만 꺼내고, 값은 원장에서 다시 읽는다. 지운 행은 정보계에서도 지운다.
 * 다음 시작 SCN 은 이번 끝 SCN 과, 아직 끝나지 않은 트랜잭션 가운데 가장 오래된 것의 시작 SCN 가운데 작은 값이다.
 * 그래야 오래 걸리는 트랜잭션이 늦게 커밋해도 빠지지 않는다. 같은 변경을 다시 읽어도 결과는 같다.
 */
final class LogMinerCdc {
    private static final String JOB = "LOG_CDC";
    private static final Pattern KEY = Pattern.compile("\"TX_NO\" = '([^']+)'");
    private static final Pattern INSERT_KEY = Pattern.compile("values \\('([^']+)'");

    private LogMinerCdc() {
    }

    static void run() throws Exception {
        try (Connection info = Db.info(); Connection cdc = Db.cdc()) {
            long end = scalar(cdc, "SELECT current_scn FROM v$database");
            String mark = TxMerge.mark(info, JOB);
            if (mark == null) {
                TxMerge.saveMark(info, JOB, Long.toString(end));
                info.commit();
                System.out.println("기준 SCN 을 정했습니다: " + end);
                return;
            }
            long start = Long.parseLong(mark);
            long runId = LoadLog.start(JOB, null, Long.toString(start));
            addLogs(cdc, start);
            try (CallableStatement cs = cdc.prepareCall(
                    "BEGIN DBMS_LOGMNR.START_LOGMNR(STARTSCN => ?, ENDSCN => ?, OPTIONS => "
                            + "DBMS_LOGMNR.DICT_FROM_ONLINE_CATALOG + DBMS_LOGMNR.COMMITTED_DATA_ONLY); END;")) {
                cs.setLong(1, start);
                cs.setLong(2, end);
                cs.execute();
            }
            List<String[]> changes = new ArrayList<>();
            try (PreparedStatement ps = cdc.prepareStatement("""
                    SELECT scn, operation, sql_redo FROM v$logmnr_contents
                     WHERE src_con_name = ? AND seg_owner = 'CORE' AND table_name = 'TX_HIST'
                       AND operation IN ('INSERT', 'UPDATE', 'DELETE')""")) {
                // 원장 테이블이 있는 PDB 이름(19c 는 ORCLPDB1). CDB 에서 읽으므로 다른 PDB 의 변경을 거른다.
                ps.setString(1, Db.pdb());
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    String op = rs.getString(2);
                    Matcher m = ("INSERT".equals(op) ? INSERT_KEY : KEY).matcher(rs.getString(3));
                    if (!m.find()) {
                        // 기본 키 보조 로깅이 없으면 UPDATE 문에 TX_NO 가 없고 ROWID 만 남는다. 건너뛰면 변경이 조용히 빠지므로 멈춘다.
                        throw new IllegalStateException("SCN " + rs.getString(1) + " " + op
                                + " 에서 TX_NO 를 찾지 못했습니다. 기본 키 보조 로깅을 확인합니다: " + rs.getString(3));
                    }
                    changes.add(new String[] {rs.getString(1), op, m.group(1)});
                }
            } finally {
                try (CallableStatement cs = cdc.prepareCall("BEGIN DBMS_LOGMNR.END_LOGMNR; END;")) {
                    cs.execute();
                }
            }
            int applied = 0;
            for (String[] ch : changes) {
                int n = "DELETE".equals(ch[1]) ? TxMerge.delete(info, ch[2]) : TxMerge.upsertFromCore(info, ch[2]);
                applied += n;
                System.out.printf("  SCN %s %-6s %s 반영 %d행%n", ch[0], ch[1], ch[2], n);
            }
            long oldest = scalar(cdc, "SELECT NVL(MIN(start_scn), 0) FROM v$transaction");
            long next = oldest > 0 && oldest < end ? oldest : end;
            TxMerge.saveMark(info, JOB, Long.toString(next));
            info.commit();
            System.out.printf("리두 로그 방식: SCN %d~%d, 읽은 변경 %d, 반영한 행 %d, 다음 시작 SCN %d%s%n", start, end,
                    changes.size(), applied, next, next < end ? " (진행 중인 트랜잭션의 시작 SCN)" : "");
            LoadLog.finish(runId, "OK", changes.size(), applied, Long.toString(next), null);
        }
    }

    /** 시작 SCN 이후의 보관 로그와, 보관되지 않은 온라인 리두 로그를 LogMiner 에 넣는다. */
    private static void addLogs(Connection cdc, long start) throws SQLException {
        Set<Long> seqs = new HashSet<>();
        List<String> files = new ArrayList<>();
        try (PreparedStatement ps = cdc.prepareStatement("""
                SELECT sequence#, name FROM v$archived_log
                 WHERE next_change# > ? AND dest_id = 1 AND deleted = 'NO' AND name IS NOT NULL ORDER BY sequence#""")) {
            ps.setLong(1, start);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    seqs.add(rs.getLong(1));
                    files.add(rs.getString(2));
                }
            }
        }
        try (PreparedStatement ps = cdc.prepareStatement("""
                SELECT l.sequence#, MIN(f.member) FROM v$log l JOIN v$logfile f ON f.group# = l.group#
                 WHERE l.status <> 'UNUSED' GROUP BY l.sequence# ORDER BY l.sequence#""");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                if (!seqs.contains(rs.getLong(1))) {
                    files.add(rs.getString(2));
                }
            }
        }
        for (String f : files) {
            try (CallableStatement cs = cdc.prepareCall("BEGIN DBMS_LOGMNR.ADD_LOGFILE(LOGFILENAME => ?); END;")) {
                cs.setString(1, f);
                cs.execute();
            }
        }
    }

    private static long scalar(Connection c, String sql) throws SQLException {
        try (var st = c.createStatement(); var rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getLong(1);
        }
    }
}
