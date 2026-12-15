package com.example.deposit.txn;

import com.example.deposit.account.AccountNumber;
import com.example.deposit.account.DepositException;
import com.example.deposit.closing.DailyCloseService;
import com.example.deposit.restrict.Restrictions;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.sql.DataSource;

/** 입금과 출금 거래. 잔액 갱신과 거래 내역 등록을 트랜잭션 하나로 처리한다. */
public class TransactionService {

    private static final long MAX_AMOUNT = 999_999_999_999L;

    private final DataSource dataSource;

    public TransactionService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public TxnResult deposit(TxnRequest req) {
        return process(TxnType.DEPOSIT, req);
    }

    public TxnResult withdraw(TxnRequest req) {
        return process(TxnType.WITHDRAW, req);
    }

    private TxnResult process(TxnType type, TxnRequest req) {
        validate(req);
        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try {
                DailyCloseService.checkOpen(conn, req.bizDate());
                Account account = lockAccount(conn, req.accountNo());
                checkAccount(type, account);
                if (type == TxnType.WITHDRAW) {
                    Restrictions.checkWithdraw(conn, req.accountNo(), account.balance(), req.amount());
                }

                long balance = type == TxnType.DEPOSIT
                        ? account.balance() + req.amount()
                        : account.balance() - req.amount();
                if (balance < 0) {
                    throw new DepositException("E405", String.format("잔액이 부족합니다. 잔액 %,d원, 출금 요청 %,d원",
                            account.balance(), req.amount()));
                }
                int txnSeq = account.lastTxnSeq() + 1;

                updateAccount(conn, req, balance, txnSeq);
                long txnNo = insertHistory(conn, type, req, txnSeq, balance);
                conn.commit();
                return new TxnResult(txnNo, txnSeq, balance);
            } catch (RuntimeException | SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("DB 처리 중 오류", e);
        }
    }

    /** DB에 접속하기 전에 입력값만 확인한다. */
    private void validate(TxnRequest req) {
        if (req.accountNo() == null || !AccountNumber.isValid(req.accountNo())) {
            throw new DepositException("E401", "계좌번호가 올바르지 않습니다: " + req.accountNo());
        }
        if (req.amount() <= 0 || req.amount() > MAX_AMOUNT) {
            throw new DepositException("E404", "거래 금액이 올바르지 않습니다: " + req.amount());
        }
    }

    private record Account(String status, String depositType, long balance, int lastTxnSeq) {
    }

    /** 계좌 행을 잠그고 읽는다. 다른 거래는 이 트랜잭션이 끝날 때까지 같은 행을 잠글 수 없다. */
    private Account lockAccount(Connection conn, String accountNo) throws SQLException {
        String sql = """
                SELECT a.status, p.deposit_type, a.balance, a.last_txn_seq
                  FROM account a
                  JOIN product p ON p.product_code = a.product_code
                 WHERE a.account_no = ?
                   FOR UPDATE OF a.balance
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new DepositException("E401", "없는 계좌입니다: " + accountNo);
                }
                return new Account(rs.getString(1), rs.getString(2), rs.getLong(3), rs.getInt(4));
            }
        }
    }

    private void checkAccount(TxnType type, Account account) {
        if (!"A".equals(account.status())) {
            throw new DepositException("E402", "해지된 계좌입니다");
        }
        if (!"D".equals(account.depositType())) {
            throw new DepositException("E403", "입출금이 자유로운 예금만 " + type.label() + "할 수 있습니다");
        }
    }

    private void updateAccount(Connection conn, TxnRequest req, long balance, int txnSeq) throws SQLException {
        String sql = """
                UPDATE account
                   SET balance = ?, last_txn_seq = ?, last_txn_date = ?
                 WHERE account_no = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, balance);
            ps.setInt(2, txnSeq);
            ps.setDate(3, Date.valueOf(req.bizDate()));
            ps.setString(4, req.accountNo());
            ps.executeUpdate();
        }
    }

    private long insertHistory(Connection conn, TxnType type, TxnRequest req, int txnSeq, long balance)
            throws SQLException {
        long txnNo;
        try (PreparedStatement ps = conn.prepareStatement("SELECT txn_seq.NEXTVAL FROM dual");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            txnNo = rs.getLong(1);
        }
        String sql = """
                INSERT INTO txn_history
                    (txn_no, account_no, txn_seq, biz_date, txn_type, channel, amount, balance_after, memo)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, txnNo);
            ps.setString(2, req.accountNo());
            ps.setInt(3, txnSeq);
            ps.setDate(4, Date.valueOf(req.bizDate()));
            ps.setString(5, type.code());
            ps.setString(6, req.channel());
            ps.setLong(7, req.amount());
            ps.setLong(8, balance);
            ps.setString(9, req.memo());
            ps.executeUpdate();
        }
        return txnNo;
    }
}
