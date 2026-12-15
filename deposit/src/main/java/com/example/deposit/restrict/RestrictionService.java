package com.example.deposit.restrict;

import com.example.deposit.account.DepositException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.sql.DataSource;

/** 계좌 제한을 등록하고 해제한다. 출금, 해지와 같은 계좌 행을 잠가 순서를 맞춘다. */
public class RestrictionService {

    private final DataSource dataSource;

    public RestrictionService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * 제한을 등록하고 제한 번호를 돌려준다.
     *
     * @param amount 금액 제한이면 제한 금액, 계좌 전부 제한이면 null
     * @param regDoc 등록 근거 문서의 번호(신고서, 압류명령, 통지서 등)
     */
    public long register(String accountNo, String type, Long amount, String regDoc, LocalDate regDate) {
        if (regDoc == null || regDoc.isBlank()) {
            throw new DepositException("E905", "등록 근거 문서가 없습니다");
        }
        return inTransaction(conn -> {
            String depositType = lockAccount(conn, accountNo);
            boolean whole = wholeAccount(conn, type);
            if (whole && amount != null) {
                throw new DepositException("E908", "계좌 전부 제한에는 금액을 넣지 않습니다: " + type);
            }
            if (!whole && (amount == null || amount <= 0)) {
                throw new DepositException("E908", "금액 제한에는 제한 금액이 있어야 합니다: " + type);
            }
            boolean claim = type.equals("03") || type.equals("04") || type.equals("05");
            if (claim) {
                for (Restrictions.Active a : Restrictions.active(conn, accountNo)) {
                    if (a.type().equals("02")) {
                        throw new DepositException("E903",
                                "전기통신금융사기로 지급정지된 계좌에는 압류와 질권을 등록할 수 없습니다");
                    }
                }
            }
            if (type.equals("05") && "D".equals(depositType)) {
                throw new DepositException("E904", "입출금이 자유로운 예금에는 질권을 설정할 수 없습니다");
            }
            long no;
            try (PreparedStatement ps = conn.prepareStatement("SELECT restriction_seq.NEXTVAL FROM dual");
                 ResultSet rs = ps.executeQuery()) {
                rs.next();
                no = rs.getLong(1);
            }
            try (PreparedStatement ps = conn.prepareStatement("""
                    INSERT INTO account_restriction
                        (restriction_no, account_no, restrict_type, amount, reg_date, reg_doc)
                    VALUES (?, ?, ?, ?, ?, ?)""")) {
                ps.setLong(1, no);
                ps.setString(2, accountNo);
                ps.setString(3, type);
                if (amount == null) {
                    ps.setNull(4, java.sql.Types.NUMERIC);
                } else {
                    ps.setLong(4, amount);
                }
                ps.setDate(5, Date.valueOf(regDate));
                ps.setString(6, regDoc);
                ps.executeUpdate();
            }
            return no;
        });
    }

    /** 제한을 해제한다. 해제 근거 문서가 없으면 거절한다. */
    public void release(long restrictionNo, String releaseDoc, LocalDate releaseDate) {
        if (releaseDoc == null || releaseDoc.isBlank()) {
            throw new DepositException("E905", "해제 근거 문서가 없습니다: 제한 " + restrictionNo);
        }
        inTransaction(conn -> {
            String accountNo;
            LocalDate released;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT account_no, release_date FROM account_restriction WHERE restriction_no = ?")) {
                ps.setLong(1, restrictionNo);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new DepositException("E901", "없는 제한입니다: " + restrictionNo);
                    }
                    accountNo = rs.getString(1);
                }
            }
            lockAccount(conn, accountNo);
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT release_date FROM account_restriction WHERE restriction_no = ?")) {
                ps.setLong(1, restrictionNo);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    Date d = rs.getDate(1);
                    released = d == null ? null : d.toLocalDate();
                }
            }
            if (released != null) {
                throw new DepositException("E902", "이미 해제한 제한입니다: " + restrictionNo + " (" + released + ")");
            }
            try (PreparedStatement ps = conn.prepareStatement("""
                    UPDATE account_restriction
                       SET release_date = ?, release_doc = ?
                     WHERE restriction_no = ?""")) {
                ps.setDate(1, Date.valueOf(releaseDate));
                ps.setString(2, releaseDoc);
                ps.setLong(3, restrictionNo);
                ps.executeUpdate();
            }
            return null;
        });
    }

    /** 계좌의 잔액과 지급 가능 금액을 조회한다. */
    public long[] balanceAndPayable(String accountNo) {
        return inTransaction(conn -> {
            long balance;
            try (PreparedStatement ps = conn.prepareStatement("SELECT balance FROM account WHERE account_no = ?")) {
                ps.setString(1, accountNo);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new DepositException("E401", "없는 계좌입니다: " + accountNo);
                    }
                    balance = rs.getLong(1);
                }
            }
            return new long[] {balance, Restrictions.payable(balance, Restrictions.active(conn, accountNo))};
        });
    }

    /** 계좌 행을 잠그고 예금 종류를 돌려준다. 해지된 계좌에는 제한을 등록하거나 해제하지 않는다. */
    private String lockAccount(Connection conn, String accountNo) throws SQLException {
        String sql = """
                SELECT a.status, p.deposit_type
                  FROM account a
                  JOIN product p ON p.product_code = a.product_code
                 WHERE a.account_no = ?
                   FOR UPDATE OF a.balance""";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new DepositException("E401", "없는 계좌입니다: " + accountNo);
                }
                if (!"A".equals(rs.getString(1))) {
                    throw new DepositException("E402", "해지된 계좌입니다: " + accountNo);
                }
                return rs.getString(2);
            }
        }
    }

    private boolean wholeAccount(Connection conn, String type) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT scope FROM restriction_type WHERE restrict_type = ?")) {
            ps.setString(1, type);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new DepositException("E901", "없는 제한 종류입니다: " + type);
                }
                return "A".equals(rs.getString(1));
            }
        }
    }

    private interface Work<T> {
        T run(Connection conn) throws SQLException;
    }

    private <T> T inTransaction(Work<T> work) {
        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try {
                T result = work.run(conn);
                conn.commit();
                return result;
            } catch (RuntimeException | SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("DB 처리 중 오류", e);
        }
    }
}
