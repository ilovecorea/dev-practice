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
        // 자동 커밋을 끄고, 메서드가 끝날 때 inTx 에서 커밋하거나 롤백한다.
        this.conn.setAutoCommit(false);
    }

    /** 계좌를 개설하고 계좌번호를 돌려준다. 정기예금은 개설할 때 가입 금액을 입금한다. */
    public String open(long custId, String product, long amount, BigDecimal rate, LocalDate date) throws SQLException {
        return inTx(() -> {
            // 과목 코드: 정기예금(TDA)은 02, 입출금 예금(DDA)은 01
            String subject = "TDA".equals(product) ? "02" : "01";
            // 계좌 일련번호는 시퀀스에서 받는다.
            long seq;
            try (PreparedStatement ps = conn.prepareStatement("SELECT acct_seq.NEXTVAL FROM dual");
                 ResultSet rs = ps.executeQuery()) {
                rs.next();
                seq = rs.getLong(1);
            }
            // 계좌번호는 지점(101)-과목-일련번호 6자리다. 실습에서는 지점을 하나만 쓴다.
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
            // 가입 금액이 있으면 개설 거래(OPN)를 거래 내역에 남긴다.
            if (amount > 0) {
                history(accountNo, "OPN", amount, date);
            }
            return accountNo;
        });
    }

    /** 입금한다. 해지된 계좌면 E102, 없는 계좌면 E100 오류를 던진다. */
    public void deposit(String accountNo, long amount, LocalDate date) throws SQLException {
        inTx(() -> {
            checkActive(accountNo);
            update(accountNo, amount);
            history(accountNo, "DEP", amount, date);
            return null;
        });
    }

    /** 출금한다. 잔액이 모자라면 E101 오류를 던지고 잔액은 그대로 둔다. */
    public void withdraw(String accountNo, long amount, LocalDate date) throws SQLException {
        inTx(() -> {
            checkActive(accountNo);
            // 잔액을 읽으면서 행을 잠가, 확인한 잔액이 출금할 때까지 바뀌지 않게 한다.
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
            // 이자는 정기예금(TDA)에만 계산한다. 기간은 개설일부터 해지일 전날까지다.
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
            // 이자 지급(INT)과 해지(CLS)를 거래 내역에 따로 남긴다.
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

    /** 잔액을 읽는다. 잠그지 않는 조회다. */
    public long balance(String accountNo) throws SQLException {
        return queryLong("SELECT balance FROM account WHERE account_no = ?", accountNo);
    }

    /** 계좌 상태를 읽는다. ACT 는 정상, CLS 는 해지다. */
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

    /** 잔액을 읽으면서 행을 잠근다(SELECT ... FOR UPDATE). 잠금은 트랜잭션이 끝날 때 풀린다. */
    private long lockBalance(String accountNo) throws SQLException {
        return queryLong("SELECT balance FROM account WHERE account_no = ? FOR UPDATE", accountNo);
    }

    /** 잔액에 delta 를 더한다. 출금은 음수로 넘긴다. */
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

    /** 거래 내역을 한 건 남긴다. type 은 OPN 개설, DEP 입금, WDR 출금, INT 이자, CLS 해지다. */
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

    /** 계좌번호 하나를 조건으로 숫자 하나를 읽는다. 행이 없으면 E100 오류를 던진다. */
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

    /** 트랜잭션 안에서 실행할 작업. SQLException 을 던질 수 있게 따로 정의했다. */
    private interface Work<T> {
        T run() throws SQLException;
    }

    /** 작업이 끝나면 커밋하고, 예외가 나면 롤백한 뒤 그 예외를 다시 던진다. */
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
