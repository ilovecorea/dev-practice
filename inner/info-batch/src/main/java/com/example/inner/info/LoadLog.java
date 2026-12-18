package com.example.inner.info;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** 적재 작업마다 info.load_log 에 한 줄을 남긴다. 시작할 때 RUNNING 으로 넣고 끝날 때 결과를 적는다. */
final class LoadLog {
    private LoadLog() {
    }

    static long start(String job, String baseDt, String markFrom) throws SQLException {
        try (Connection c = Db.info();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO load_log (job_name, base_dt, mark_from, started_ts, status) VALUES (?, ?, ?, SYSTIMESTAMP, 'RUNNING')",
                     new String[] {"RUN_ID"})) {
            ps.setString(1, job);
            ps.setString(2, baseDt);
            ps.setString(3, markFrom);
            ps.executeUpdate();
            try (var rs = ps.getGeneratedKeys()) {
                rs.next();
                long id = rs.getLong(1);
                c.commit();
                return id;
            }
        }
    }

    static void finish(long runId, String status, long read, long loaded, String markTo, String message) throws SQLException {
        try (Connection c = Db.info();
             PreparedStatement ps = c.prepareStatement("""
                     UPDATE load_log SET finished_ts = SYSTIMESTAMP, status = ?, rows_read = ?, rows_loaded = ?,
                            mark_to = ?, message = SUBSTR(?, 1, 200) WHERE run_id = ?""")) {
            ps.setString(1, status);
            ps.setLong(2, read);
            ps.setLong(3, loaded);
            ps.setString(4, markTo);
            ps.setString(5, message);
            ps.setLong(6, runId);
            ps.executeUpdate();
            c.commit();
        }
    }
}
