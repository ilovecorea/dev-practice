package com.example.deposit.closing;

import com.example.deposit.account.DepositException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.sql.DataSource;

/** 영업일 달력 테이블로 영업일을 판단한다. 달력에 없는 날은 판단하지 않고 거절한다. */
public class BusinessCalendar {

    private final DataSource dataSource;

    public BusinessCalendar(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public boolean isBusinessDay(LocalDate date) {
        try (Connection conn = dataSource.getConnection()) {
            return isBusinessDay(conn, date);
        } catch (SQLException e) {
            throw new IllegalStateException("DB 처리 중 오류", e);
        }
    }

    /** date 다음의 첫 영업일. 결산 원가일과 마감 후 다음 영업일을 구할 때 쓴다. */
    public LocalDate nextBusinessDay(LocalDate date) {
        String sql = """
                SELECT MIN(cal_date)
                  FROM business_calendar
                 WHERE cal_date > ? AND business_yn = 'Y'""";
        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                Date d = rs.getDate(1);
                if (d == null) {
                    throw new DepositException("E611", "달력에 다음 영업일이 없습니다: " + date);
                }
                return d.toLocalDate();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("DB 처리 중 오류", e);
        }
    }

    static boolean isBusinessDay(Connection conn, LocalDate date) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT business_yn FROM business_calendar WHERE cal_date = ?")) {
            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new DepositException("E611", "달력에 없는 날짜입니다: " + date);
                }
                return "Y".equals(rs.getString(1));
            }
        }
    }
}
