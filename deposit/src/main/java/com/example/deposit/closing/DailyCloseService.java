package com.example.deposit.closing;

import com.example.deposit.account.DepositException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import javax.sql.DataSource;

/**
 * 일마감. 영업일 하루의 거래를 집계하고, 그날 거래마다 거래 후 잔액이 직전 거래의 잔액과 이어지는지 대사한 뒤
 * 마감 행을 등록한다. 마감 행이 있는 날에는 거래 서비스가 거래를 받지 않는다.
 */
public class DailyCloseService {

    /** 마감 결과. exceptions 는 예외로 등록해 마감한 계좌 수다. */
    public record Result(LocalDate bizDate, long txnCount, long credit, long debit, int exceptions) {
    }

    /** 잔액이 이어지지 않는 거래. expected 는 직전 거래의 잔액에 이 거래 금액을 더하거나 뺀 값이다. */
    public record Mismatch(String accountNo, int txnSeq, String txnType, long expected, long actual) {
    }

    private final DataSource dataSource;

    public DailyCloseService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Result close(LocalDate bizDate) {
        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 마감끼리 동시에 실행되지 않게 마감 테이블을 잠근다. 거래 서비스는 이 테이블을 읽기만 한다.
                try (Statement st = conn.createStatement()) {
                    st.execute("LOCK TABLE daily_close IN EXCLUSIVE MODE");
                }
                if (!BusinessCalendar.isBusinessDay(conn, bizDate)) {
                    throw new DepositException("E611", "영업일이 아닙니다: " + bizDate);
                }
                checkOrder(conn, bizDate);

                long[] sums = daySums(conn, bizDate);
                Set<String> excepted = exceptions(conn, bizDate);
                Set<String> unresolved = new TreeSet<>();
                for (Mismatch m : mismatches(conn, bizDate)) {
                    if (!excepted.contains(m.accountNo())) {
                        unresolved.add(m.accountNo());
                    }
                }
                if (!unresolved.isEmpty()) {
                    throw new DepositException("E615", "잔액이 이어지지 않는 계좌가 있습니다: " + unresolved);
                }
                try (PreparedStatement ps = conn.prepareStatement("""
                        INSERT INTO daily_close (biz_date, txn_count, credit_amt, debit_amt, exception_cnt)
                        VALUES (?, ?, ?, ?, ?)""")) {
                    ps.setDate(1, Date.valueOf(bizDate));
                    ps.setLong(2, sums[0]);
                    ps.setLong(3, sums[1]);
                    ps.setLong(4, sums[2]);
                    ps.setInt(5, excepted.size());
                    ps.executeUpdate();
                }
                conn.commit();
                return new Result(bizDate, sums[0], sums[1], sums[2], excepted.size());
            } catch (RuntimeException | SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("DB 처리 중 오류", e);
        }
    }

    /** 이미 마감한 날이거나, 마감하지 않은 이전 영업일이 있으면 거절한다. */
    private void checkOrder(Connection conn, LocalDate bizDate) throws SQLException {
        LocalDate last;
        try (PreparedStatement ps = conn.prepareStatement("SELECT MAX(biz_date) FROM daily_close");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            Date d = rs.getDate(1);
            last = d == null ? null : d.toLocalDate();
        }
        if (last == null) {
            return;
        }
        if (!bizDate.isAfter(last)) {
            throw new DepositException("E612", "이미 마감한 영업일입니다: " + bizDate + " (마지막 마감일 " + last + ")");
        }
        try (PreparedStatement ps = conn.prepareStatement("""
                SELECT MIN(cal_date) FROM business_calendar WHERE cal_date > ? AND business_yn = 'Y'""")) {
            ps.setDate(1, Date.valueOf(last));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                Date d = rs.getDate(1);
                if (d == null) {
                    throw new DepositException("E611", "달력에 다음 영업일이 없습니다: " + last);
                }
                LocalDate next = d.toLocalDate();
                if (!next.equals(bizDate)) {
                    throw new DepositException("E613", "이전 영업일을 먼저 마감해야 합니다: " + next);
                }
            }
        }
    }

    /** 그날 거래 건수, 잔액을 늘린 금액, 잔액을 줄인 금액. */
    private long[] daySums(Connection conn, LocalDate bizDate) throws SQLException {
        String sql = """
                SELECT COUNT(*),
                       NVL(SUM(CASE WHEN txn_type IN ('10', '21', '30', '31') THEN amount END), 0),
                       NVL(SUM(CASE WHEN txn_type IN ('11', '20', '40') THEN amount END), 0)
                  FROM txn_history
                 WHERE biz_date = ?""";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(bizDate));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return new long[] {rs.getLong(1), rs.getLong(2), rs.getLong(3)};
            }
        }
    }

    /**
     * 그날 거래 가운데 거래 후 잔액이 직전 거래(같은 계좌의 바로 앞 거래 순번)의 잔액과 이어지지 않는 거래.
     * 직전 거래가 없으면 0원에서 시작한다.
     */
    public List<Mismatch> mismatches(LocalDate bizDate) {
        try (Connection conn = dataSource.getConnection()) {
            return mismatches(conn, bizDate);
        } catch (SQLException e) {
            throw new IllegalStateException("DB 처리 중 오류", e);
        }
    }

    private List<Mismatch> mismatches(Connection conn, LocalDate bizDate) throws SQLException {
        String sql = """
                SELECT account_no, txn_seq, txn_type, expected, balance_after
                  FROM (SELECT account_no, txn_seq, txn_type, biz_date, balance_after,
                               NVL(LAG(balance_after) OVER (PARTITION BY account_no ORDER BY txn_seq), 0)
                               + CASE WHEN txn_type IN ('10', '21', '30', '31') THEN amount ELSE -amount END
                               AS expected
                          FROM txn_history
                         WHERE account_no IN (SELECT account_no FROM txn_history WHERE biz_date = ?))
                 WHERE biz_date = ?
                   AND expected <> balance_after
                 ORDER BY account_no, txn_seq""";
        List<Mismatch> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(bizDate));
            ps.setDate(2, Date.valueOf(bizDate));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Mismatch(rs.getString(1), rs.getInt(2), rs.getString(3), rs.getLong(4),
                            rs.getLong(5)));
                }
            }
        }
        return list;
    }

    /** 담당자가 원인을 확인한 계좌를 그날 마감의 예외로 등록한다. 원인이 없으면 등록하지 않는다. */
    public void addException(LocalDate bizDate, String accountNo, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new DepositException("E616", "예외로 등록하려면 원인을 적어야 합니다: " + accountNo);
        }
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO close_exception (biz_date, account_no, reason) VALUES (?, ?, ?)")) {
            ps.setDate(1, Date.valueOf(bizDate));
            ps.setString(2, accountNo);
            ps.setString(3, reason);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("DB 처리 중 오류", e);
        }
    }

    private Set<String> exceptions(Connection conn, LocalDate bizDate) throws SQLException {
        Set<String> set = new TreeSet<>();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT account_no FROM close_exception WHERE biz_date = ?")) {
            ps.setDate(1, Date.valueOf(bizDate));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    set.add(rs.getString(1));
                }
            }
        }
        return set;
    }

    /** 마감한 영업일이면 거래를 거절한다. 거래 서비스가 자기 트랜잭션 안에서 호출한다. */
    public static void checkOpen(Connection conn, LocalDate bizDate) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM daily_close WHERE biz_date = ?")) {
            ps.setDate(1, Date.valueOf(bizDate));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                if (rs.getInt(1) > 0) {
                    throw new DepositException("E614", "마감한 영업일에는 거래할 수 없습니다: " + bizDate);
                }
            }
        }
    }
}
