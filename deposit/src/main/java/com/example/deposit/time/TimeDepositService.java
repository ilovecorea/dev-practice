package com.example.deposit.time;

import com.example.deposit.account.DepositException;
import com.example.deposit.interest.InterestCalculator;
import com.example.deposit.interest.RateRepository;
import com.example.deposit.restrict.Restrictions;
import com.example.deposit.tax.WithholdingService;
import com.example.deposit.txn.TxnType;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

/** 정기예금의 신규 예치와 해지. 해지 이자는 약정이율, 만기후 이율, 중도해지이율로 나눠 계산한다. */
public class TimeDepositService {

    private final DataSource dataSource;
    private final RateRepository rates;
    private final WithholdingService withholding;

    public TimeDepositService(DataSource dataSource) {
        this(dataSource, null);
    }

    /** withholding 을 넘기면 해지이자에서 세금을 원천징수한다(9편). */
    public TimeDepositService(DataSource dataSource, WithholdingService withholding) {
        this.dataSource = dataSource;
        this.rates = new RateRepository(dataSource);
        this.withholding = withholding;
    }

    private record Account(String productCode, String depositType, String status, long balance, int lastTxnSeq,
                           LocalDate openDate, LocalDate maturityDate, BigDecimal contractRate) {
    }

    /** 개설일에 원금을 한 번 입금하고, 가입일의 기본이율을 약정이율로 저장한다. */
    public BigDecimal deposit(String accountNo, long amount, String channel, LocalDate bizDate) {
        if (amount <= 0) {
            throw new DepositException("E404", "거래 금액이 올바르지 않습니다: " + amount);
        }
        return inTransaction(conn -> {
            Account a = lockAccount(conn, accountNo);
            if (a.balance() > 0 || a.contractRate() != null) {
                throw new DepositException("E701", "이미 원금을 입금한 정기예금입니다: " + accountNo);
            }
            if (!bizDate.equals(a.openDate())) {
                throw new DepositException("E702", "정기예금 원금은 개설일에만 입금합니다: 개설일 " + a.openDate());
            }
            int term = termMonths(a.openDate(), a.maturityDate());
            BigDecimal rate = rates.rateOn(a.productCode(), 'B', term, a.openDate());
            try (PreparedStatement ps = conn.prepareStatement("""
                    UPDATE account SET balance = ?, last_txn_seq = ?, last_txn_date = ?,
                                       term_month = ?, contract_rate = ?
                     WHERE account_no = ?""")) {
                ps.setLong(1, amount);
                ps.setInt(2, a.lastTxnSeq() + 1);
                ps.setDate(3, Date.valueOf(bizDate));
                ps.setInt(4, term);
                ps.setBigDecimal(5, rate);
                ps.setString(6, accountNo);
                ps.executeUpdate();
            }
            insertHistory(conn, accountNo, a.lastTxnSeq() + 1, bizDate, TxnType.DEPOSIT, channel, amount, amount,
                    "정기예금 신규");
            return rate;
        });
    }

    /** 정기예금을 해지한다. 원금과 이자를 모두 지급하고 계좌를 해지 상태로 바꾼다. */
    public CloseResult close(String accountNo, String channel, LocalDate payDate) {
        return inTransaction(conn -> {
            Account a = lockAccount(conn, accountNo);
            Restrictions.checkClose(conn, accountNo);
            if (a.balance() == 0) {
                throw new DepositException("E703", "원금을 입금하지 않은 정기예금입니다: " + accountNo);
            }
            if (payDate.isBefore(a.openDate())) {
                throw new DepositException("E704", "해지일이 개설일보다 앞입니다: " + payDate);
            }
            List<CloseResult.Line> lines = new ArrayList<>();
            String closeType;
            if (payDate.isBefore(a.maturityDate())) {
                closeType = "중도해지";
                BigDecimal rate = rates.rateOn(a.productCode(), 'E', 0, a.openDate());
                lines.add(line("중도해지이율", a.balance(), a.openDate(), payDate, rate));
            } else {
                closeType = payDate.equals(a.maturityDate()) ? "만기해지" : "만기후해지";
                lines.add(line("약정이율", a.balance(), a.openDate(), a.maturityDate(), a.contractRate()));
                if (payDate.isAfter(a.maturityDate())) {
                    BigDecimal rate = rates.rateOn(a.productCode(), 'A', 0, a.openDate());
                    lines.add(line("만기후 이율", a.balance(), a.maturityDate(), payDate, rate));
                }
            }
            BigDecimal sum = BigDecimal.ZERO;
            for (CloseResult.Line l : lines) {
                sum = sum.add(l.exact());
            }
            long interest = InterestCalculator.toWon(sum);
            long payAmount = a.balance() + interest;

            int seq = a.lastTxnSeq();
            if (interest > 0) {
                seq++;
                long interestTxnNo = insertHistory(conn, accountNo, seq, payDate, TxnType.CLOSE_INTEREST, channel,
                        interest, payAmount, closeType + " 이자");
                if (withholding != null) {
                    WithholdingService.Posted tax = withholding.withhold(conn, accountNo, interestTxnNo, interest,
                            seq + 1, payAmount, payDate, channel);
                    seq = tax.txnSeq();
                    payAmount = tax.balanceAfter();
                }
            }
            seq++;
            insertHistory(conn, accountNo, seq, payDate, TxnType.WITHDRAW, channel, payAmount, 0, closeType);
            try (PreparedStatement ps = conn.prepareStatement("""
                    UPDATE account SET balance = 0, last_txn_seq = ?, last_txn_date = ?,
                                       status = 'C', close_date = ?
                     WHERE account_no = ?""")) {
                ps.setInt(1, seq);
                ps.setDate(2, Date.valueOf(payDate));
                ps.setDate(3, Date.valueOf(payDate));
                ps.setString(4, accountNo);
                ps.executeUpdate();
            }
            return new CloseResult(closeType, lines, interest, payAmount);
        });
    }

    /** 개설일에 몇 개월을 더하면 만기일이 되는지 구한다. 월말 가입이면 MONTHS.between 이 한 달 적게 나온다. */
    public static int termMonths(LocalDate openDate, LocalDate maturityDate) {
        int months = (int) ChronoUnit.MONTHS.between(openDate, maturityDate);
        return openDate.plusMonths(months).equals(maturityDate) ? months : months + 1;
    }

    private static CloseResult.Line line(String name, long principal, LocalDate from, LocalDate to, BigDecimal rate) {
        long days = InterestCalculator.days(from, to);
        return new CloseResult.Line(name, from, to, days, rate, InterestCalculator.exact(principal, rate, days));
    }

    private Account lockAccount(Connection conn, String accountNo) throws SQLException {
        String sql = """
                SELECT a.product_code, p.deposit_type, a.status, a.balance, a.last_txn_seq,
                       a.open_date, a.maturity_date, a.contract_rate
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
                Account a = new Account(rs.getString(1), rs.getString(2), rs.getString(3), rs.getLong(4),
                        rs.getInt(5), rs.getDate(6).toLocalDate(), rs.getDate(7) == null ? null
                        : rs.getDate(7).toLocalDate(), rs.getBigDecimal(8));
                if (!"T".equals(a.depositType())) {
                    throw new DepositException("E403", "정기예금 계좌가 아닙니다: " + accountNo);
                }
                if (!"A".equals(a.status())) {
                    throw new DepositException("E402", "해지된 계좌입니다: " + accountNo);
                }
                return a;
            }
        }
    }

    /** 거래 내역을 등록하고 거래번호를 돌려준다. */
    private long insertHistory(Connection conn, String accountNo, int txnSeq, LocalDate bizDate, TxnType type,
                               String channel, long amount, long balanceAfter, String memo) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("""
                INSERT INTO txn_history
                    (txn_no, account_no, txn_seq, biz_date, txn_type, channel, amount, balance_after, memo)
                VALUES (txn_seq.NEXTVAL, ?, ?, ?, ?, ?, ?, ?, ?)""")) {
            ps.setString(1, accountNo);
            ps.setInt(2, txnSeq);
            ps.setDate(3, Date.valueOf(bizDate));
            ps.setString(4, type.code());
            ps.setString(5, channel);
            ps.setLong(6, amount);
            ps.setLong(7, balanceAfter);
            ps.setString(8, memo);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = conn.prepareStatement("SELECT txn_seq.CURRVAL FROM dual");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getLong(1);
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
