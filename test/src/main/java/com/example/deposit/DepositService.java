package com.example.deposit;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

/** 계좌 개설, 입금, 출금, 해지를 처리한다. 메서드 하나가 트랜잭션 하나다. */
public class DepositService {

    private final Connection conn;
    private final InterestCalculator calculator = new InterestCalculator();

    /** 실습용 정기예금의 계약 기간(개월)과 중도 해지 이율. */
    static final int TERM_MONTHS = 12;
    static final BigDecimal EARLY_RATE = new BigDecimal("0.01");

    public DepositService(Connection conn) throws SQLException {
        this.conn = conn;
        this.conn.setAutoCommit(false);
    }

    /** 계좌를 개설하고 계좌번호를 돌려준다. 정기예금은 개설할 때 가입 금액을 입금한다. */
    public String open(long custId, String product, long amount, BigDecimal rate, LocalDate date) throws SQLException {
        return inTx(() -> {
            String subject = "TDA".equals(product) ? "02" : "01";
            long seq;
            try (PreparedStatement ps = conn.prepareStatement("SELECT acct_seq.NEXTVAL FROM dual");
                 ResultSet rs = ps.executeQuery()) {
                rs.next();
                seq = rs.getLong(1);
            }
            String accountNo = "101-" + subject + "-" + String.format("%06d", seq);
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO account (account_no, cust_id, product_cd, open_date, rate, balance, status) "
                            + "VALUES (?, ?, ?, ?, ?, ?, 'ACT')")) {
                ps.setString(1, accountNo);
                ps.setLong(2, custId);
                ps.setString(3, product);
                ps.setDate(4, Date.valueOf(date));
                ps.setBigDecimal(5, rate);
                ps.setLong(6, amount);
                ps.executeUpdate();
            }
            if (amount > 0) {
                history(accountNo, "OPN", amount, date);
            }
            return accountNo;
        });
    }

    public void deposit(String accountNo, long amount, LocalDate date) throws SQLException {
        inTx(() -> {
            checkActive(accountNo);
            update(accountNo, amount);
            history(accountNo, "DEP", amount, date);
            return null;
        });
    }

    public void withdraw(String accountNo, long amount, LocalDate date) throws SQLException {
        inTx(() -> {
            checkActive(accountNo);
            if (lockBalance(accountNo) < amount) {
                throw new DepositException("E101", "잔액이 부족합니다: " + accountNo);
            }
            update(accountNo, -amount);
            history(accountNo, "WDR", amount, date);
            return null;
        });
    }

    /** 계좌를 해지하고 고객에게 지급할 금액(잔액과 이자)을 돌려준다. */
    public long close(String accountNo, LocalDate date) throws SQLException {
        return inTx(() -> {
            checkActive(accountNo);
            long balance = lockBalance(accountNo);
            long interest = 0;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT product_cd, rate, open_date FROM account WHERE account_no = ?")) {
                ps.setString(1, accountNo);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    if ("TDA".equals(rs.getString(1))) {
                        LocalDate openDate = rs.getDate(3).toLocalDate();
                        // 만기 전에 해지하면 약정 이율 대신 중도 해지 이율을 적용한다.
                        BigDecimal rate = date.isBefore(openDate.plusMonths(TERM_MONTHS)) ? EARLY_RATE : rs.getBigDecimal(2);
                        interest = calculator.interest(balance, rate, openDate, date);
                    }
                }
            }
            if (interest > 0) {
                history(accountNo, "INT", interest, date);
            }
            long payout = balance + interest;
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE account SET balance = 0, status = 'CLS', close_date = ? WHERE account_no = ?")) {
                ps.setDate(1, Date.valueOf(date));
                ps.setString(2, accountNo);
                ps.executeUpdate();
            }
            history(accountNo, "CLS", payout, date);
            return payout;
        });
    }

    public long balance(String accountNo) throws SQLException {
        return queryLong("SELECT balance FROM account WHERE account_no = ?", accountNo);
    }

    public String status(String accountNo) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT status FROM account WHERE account_no = ?")) {
            ps.setString(1, accountNo);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getString(1);
            }
        }
    }

    /** 해지된 계좌에는 거래할 수 없다. 상태를 읽으면서 행을 잠가, 확인과 변경 사이에 다른 거래가 끼지 않게 한다. */
    private void checkActive(String accountNo) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT status FROM account WHERE account_no = ? FOR UPDATE")) {
            ps.setString(1, accountNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new DepositException("E100", "계좌가 없습니다: " + accountNo);
                }
                if (!"ACT".equals(rs.getString(1))) {
                    throw new DepositException("E102", "해지된 계좌입니다: " + accountNo);
                }
            }
        }
    }

    private long lockBalance(String accountNo) throws SQLException {
        return queryLong("SELECT balance FROM account WHERE account_no = ? FOR UPDATE", accountNo);
    }

    private void update(String accountNo, long delta) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE account SET balance = balance + ? WHERE account_no = ?")) {
            ps.setLong(1, delta);
            ps.setString(2, accountNo);
            if (ps.executeUpdate() == 0) {
                throw new DepositException("E100", "계좌가 없습니다: " + accountNo);
            }
        }
    }

    private void history(String accountNo, String type, long amount, LocalDate date) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO tx_history (account_no, tx_type, amount, tx_date) VALUES (?, ?, ?, ?)")) {
            ps.setString(1, accountNo);
            ps.setString(2, type);
            ps.setLong(3, amount);
            ps.setDate(4, Date.valueOf(date));
            ps.executeUpdate();
        }
    }

    private long queryLong(String sql, String accountNo) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new DepositException("E100", "계좌가 없습니다: " + accountNo);
                }
                return rs.getLong(1);
            }
        }
    }

    private interface Work<T> {
        T run() throws SQLException;
    }

    private <T> T inTx(Work<T> work) throws SQLException {
        try {
            T result = work.run();
            conn.commit();
            return result;
        } catch (SQLException | RuntimeException e) {
            conn.rollback();
            throw e;
        }
    }
}
