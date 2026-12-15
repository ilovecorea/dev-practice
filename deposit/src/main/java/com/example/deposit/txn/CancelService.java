package com.example.deposit.txn;

import com.example.deposit.account.DepositException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.sql.DataSource;

/** 거래 취소와 정정. 원거래를 고치거나 지우지 않고, 반대 거래를 거래 내역에 등록한다. */
public class CancelService {

    private final DataSource dataSource;

    public CancelService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** 같은 영업일에 처리한 거래를 취소한다. */
    public TxnResult cancel(long orgTxnNo, String channel, LocalDate bizDate) {
        return inTransaction(conn -> {
            Original org = findOriginal(conn, orgTxnNo);
            if (!org.bizDate().equals(bizDate)) {
                throw new DepositException("E504", "취소는 거래한 영업일에만 할 수 있습니다. 원거래 영업일 " + org.bizDate());
            }
            return reverse(conn, org, channel, "거래취소", bizDate);
        });
    }

    /** 금액을 잘못 처리한 거래를 정정한다. 원거래를 되돌린 뒤 바른 금액으로 같은 거래를 다시 등록한다. */
    public TxnResult correct(long orgTxnNo, long rightAmount, String channel, LocalDate bizDate) {
        if (rightAmount <= 0) {
            throw new DepositException("E404", "거래 금액이 올바르지 않습니다: " + rightAmount);
        }
        return inTransaction(conn -> {
            Original org = findOriginal(conn, orgTxnNo);
            reverse(conn, org, channel, "오류정정", bizDate);
            return post(conn, org.accountNo(), org.type(), rightAmount, null, channel, "정정후거래", bizDate);
        });
    }

    private interface Work {
        TxnResult run(Connection conn) throws SQLException;
    }

    private TxnResult inTransaction(Work work) {
        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try {
                TxnResult result = work.run(conn);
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

    private record Original(long txnNo, String accountNo, TxnType type, long amount, LocalDate bizDate) {
    }

    private Original findOriginal(Connection conn, long txnNo) throws SQLException {
        String sql = "SELECT account_no, txn_type, amount, biz_date FROM txn_history WHERE txn_no = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, txnNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new DepositException("E501", "없는 거래입니다: " + txnNo);
                }
                return new Original(txnNo, rs.getString(1), TxnType.of(rs.getString(2)), rs.getLong(3),
                        rs.getDate(4).toLocalDate());
            }
        }
    }

    /** 원거래의 반대 거래를 등록한다. 계좌 행을 잠근 뒤에 이미 취소했는지 확인한다. */
    private TxnResult reverse(Connection conn, Original org, String channel, String memo, LocalDate bizDate)
            throws SQLException {
        TxnType cancelType = org.type().cancelType();
        if (cancelType == null) {
            throw new DepositException("E502", "취소 거래는 다시 취소할 수 없습니다: " + org.txnNo());
        }
        lockAccount(conn, org.accountNo());
        if (alreadyCancelled(conn, org.txnNo())) {
            throw new DepositException("E503", "이미 취소한 거래입니다: " + org.txnNo());
        }
        return post(conn, org.accountNo(), cancelType, org.amount(), org.txnNo(), channel, memo, bizDate);
    }

    private boolean alreadyCancelled(Connection conn, long orgTxnNo) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM txn_history WHERE org_txn_no = ?")) {
            ps.setLong(1, orgTxnNo);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    private record Account(String status, long balance, int lastTxnSeq) {
    }

    private Account lockAccount(Connection conn, String accountNo) throws SQLException {
        String sql = "SELECT status, balance, last_txn_seq FROM account WHERE account_no = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNo);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                Account account = new Account(rs.getString(1), rs.getLong(2), rs.getInt(3));
                if (!"A".equals(account.status())) {
                    throw new DepositException("E402", "해지된 계좌입니다");
                }
                return account;
            }
        }
    }

    /** 잠근 계좌의 잔액을 바꾸고 거래 내역을 등록한다. */
    private TxnResult post(Connection conn, String accountNo, TxnType type, long amount, Long orgTxnNo,
                           String channel, String memo, LocalDate bizDate) throws SQLException {
        Account account = lockAccount(conn, accountNo);
        long balance = account.balance() + type.sign() * amount;
        if (balance < 0) {
            throw new DepositException("E405", String.format("잔액이 부족해 %s 거래를 처리할 수 없습니다. 잔액 %,d원, %s 금액 %,d원",
                    type.label(), account.balance(), type.label(), amount));
        }
        int txnSeq = account.lastTxnSeq() + 1;
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE account SET balance = ?, last_txn_seq = ?, last_txn_date = ? WHERE account_no = ?")) {
            ps.setLong(1, balance);
            ps.setInt(2, txnSeq);
            ps.setDate(3, Date.valueOf(bizDate));
            ps.setString(4, accountNo);
            ps.executeUpdate();
        }
        long txnNo;
        try (PreparedStatement ps = conn.prepareStatement("SELECT txn_seq.NEXTVAL FROM dual");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            txnNo = rs.getLong(1);
        }
        String sql = """
                INSERT INTO txn_history (txn_no, account_no, txn_seq, biz_date, txn_type, channel,
                                         amount, balance_after, memo, org_txn_no)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, txnNo);
            ps.setString(2, accountNo);
            ps.setInt(3, txnSeq);
            ps.setDate(4, Date.valueOf(bizDate));
            ps.setString(5, type.code());
            ps.setString(6, channel);
            ps.setLong(7, amount);
            ps.setLong(8, balance);
            ps.setString(9, memo);
            if (orgTxnNo == null) {
                ps.setNull(10, java.sql.Types.NUMERIC);
            } else {
                ps.setLong(10, orgTxnNo);
            }
            ps.executeUpdate();
        }
        return new TxnResult(txnNo, txnSeq, balance);
    }
}
