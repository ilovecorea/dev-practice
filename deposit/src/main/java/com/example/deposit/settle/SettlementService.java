package com.example.deposit.settle;

import com.example.deposit.account.DepositException;
import com.example.deposit.interest.InterestCalculator;
import com.example.deposit.interest.RateRepository;
import com.example.deposit.tax.WithholdingService;
import com.example.deposit.interest.RateSegment;
import com.example.deposit.txn.TxnType;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

/** 입출금이 자유로운 예금의 결산 이자를 적수로 계산해 원가일에 원금에 더한다. */
public class SettlementService {

    /** 계산 기간 안의 잔액 구간. 하루에 거래가 여러 건이면 마지막 거래의 잔액이 그날의 최종 잔액이다. */
    private static final String BALANCE_SEGMENTS = """
            SELECT seg_from, seg_to, bal
              FROM (SELECT GREATEST(biz_date, ?) AS seg_from,
                           LEAST(NVL(LEAD(biz_date) OVER (ORDER BY biz_date), ?), ?) AS seg_to,
                           bal
                      FROM (SELECT biz_date,
                                   MAX(balance_after) KEEP (DENSE_RANK LAST ORDER BY txn_seq) AS bal
                              FROM txn_history
                             WHERE account_no = ? AND biz_date < ?
                             GROUP BY biz_date))
             WHERE seg_from < seg_to
             ORDER BY seg_from""";

    private final DataSource dataSource;
    private final RateRepository rates;
    private final WithholdingService withholding;

    public SettlementService(DataSource dataSource) {
        this(dataSource, null);
    }

    /** withholding 을 넘기면 결산이자에서 세금을 원천징수한다(9편). */
    public SettlementService(DataSource dataSource, WithholdingService withholding) {
        this.dataSource = dataSource;
        this.rates = new RateRepository(dataSource);
        this.withholding = withholding;
    }

    public SettleResult settle(String accountNo, LocalDate baseDate) {
        return settle(accountNo, baseDate, SettleCalendar.payDate(baseDate));
    }

    /** 원가일을 영업일 달력으로 구해 넘긴다(11편). */
    public SettleResult settle(String accountNo, LocalDate baseDate, LocalDate payDate) {
        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Account account = lockAccount(conn, accountNo);
                if (alreadySettled(conn, accountNo, baseDate)) {
                    throw new DepositException("E601", "이미 결산한 기준일입니다: " + baseDate);
                }
                LocalDate from = lastPayDate(conn, accountNo);
                if (from == null) {
                    from = account.openDate();
                }
                if (!from.isBefore(payDate)) {
                    throw new DepositException("E602", "이자 계산 기간이 없습니다: " + from + " ~ " + payDate);
                }

                List<SettleResult.Detail> details = details(
                        balanceSegments(conn, accountNo, from, payDate),
                        rates.segments(account.productCode(), 'B', 0, from, payDate));
                long jeoksu = 0;
                BigDecimal exact = BigDecimal.ZERO;
                for (SettleResult.Detail d : details) {
                    jeoksu += d.jeoksu();
                    exact = exact.add(InterestCalculator.exact(d.jeoksu(), d.rate(), 1));
                }
                long interest = InterestCalculator.toWon(exact);

                Long txnNo = null;
                if (interest > 0) {
                    txnNo = postInterest(conn, accountNo, account, interest, payDate, baseDate);
                    if (withholding != null) {
                        WithholdingService.Posted tax = withholding.withhold(conn, accountNo, txnNo, interest,
                                account.lastTxnSeq() + 2, account.balance() + interest, payDate, "09");
                        updateBalance(conn, accountNo, tax.balanceAfter(), tax.txnSeq());
                    }
                }
                insertSettle(conn, accountNo, baseDate, from, payDate, jeoksu, interest, txnNo);
                conn.commit();
                return new SettleResult(from, payDate, payDate.toEpochDay() - from.toEpochDay(),
                        jeoksu, interest, txnNo, details);
            } catch (RuntimeException | SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("DB 처리 중 오류", e);
        }
    }

    private record Account(String productCode, long balance, int lastTxnSeq, LocalDate openDate) {
    }

    private record BalanceSegment(LocalDate from, LocalDate to, long balance) {
    }

    private Account lockAccount(Connection conn, String accountNo) throws SQLException {
        String sql = """
                SELECT a.product_code, p.deposit_type, a.status, a.balance, a.last_txn_seq, a.open_date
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
                if (!"D".equals(rs.getString(2))) {
                    throw new DepositException("E403", "입출금이 자유로운 예금만 결산합니다: " + accountNo);
                }
                if (!"A".equals(rs.getString(3))) {
                    throw new DepositException("E402", "해지된 계좌입니다: " + accountNo);
                }
                return new Account(rs.getString(1), rs.getLong(4), rs.getInt(5), rs.getDate(6).toLocalDate());
            }
        }
    }

    private boolean alreadySettled(Connection conn, String accountNo, LocalDate baseDate) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM interest_settle WHERE account_no = ? AND base_date = ?")) {
            ps.setString(1, accountNo);
            ps.setDate(2, Date.valueOf(baseDate));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    /** 직전 결산의 원가일. 결산한 적이 없으면 null 이다. */
    private LocalDate lastPayDate(Connection conn, String accountNo) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT MAX(to_date) FROM interest_settle WHERE account_no = ?")) {
            ps.setString(1, accountNo);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                Date d = rs.getDate(1);
                return d == null ? null : d.toLocalDate();
            }
        }
    }

    private List<BalanceSegment> balanceSegments(Connection conn, String accountNo, LocalDate from, LocalDate to)
            throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(BALANCE_SEGMENTS)) {
            ps.setDate(1, Date.valueOf(from));
            ps.setDate(2, Date.valueOf(to));
            ps.setDate(3, Date.valueOf(to));
            ps.setString(4, accountNo);
            ps.setDate(5, Date.valueOf(to));
            List<BalanceSegment> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new BalanceSegment(rs.getDate(1).toLocalDate(), rs.getDate(2).toLocalDate(),
                            rs.getLong(3)));
                }
            }
            return list;
        }
    }

    /** 잔액 구간과 이율 구간이 겹치는 기간마다 적수를 만든다. */
    private static List<SettleResult.Detail> details(List<BalanceSegment> balances, List<RateSegment> rateSegs) {
        List<SettleResult.Detail> list = new ArrayList<>();
        for (BalanceSegment b : balances) {
            for (RateSegment r : rateSegs) {
                LocalDate f = b.from().isAfter(r.from()) ? b.from() : r.from();
                LocalDate t = b.to().isBefore(r.to()) ? b.to() : r.to();
                if (f.isBefore(t)) {
                    list.add(new SettleResult.Detail(f, t, b.balance(), r.ratePercent()));
                }
            }
        }
        return list;
    }

    /** 원천징수 뒤의 잔액과 거래 순번을 계좌에 반영한다. 최종 거래일은 바꾸지 않는다. */
    private void updateBalance(Connection conn, String accountNo, long balance, int txnSeq) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE account SET balance = ?, last_txn_seq = ? WHERE account_no = ?")) {
            ps.setLong(1, balance);
            ps.setInt(2, txnSeq);
            ps.setString(3, accountNo);
            ps.executeUpdate();
        }
    }

    /** 결산이자 거래를 등록한다. 고객이 한 거래가 아니므로 최종 거래일은 바꾸지 않는다. */
    private long postInterest(Connection conn, String accountNo, Account account, long interest,
                              LocalDate payDate, LocalDate baseDate) throws SQLException {
        long balance = account.balance() + interest;
        int txnSeq = account.lastTxnSeq() + 1;
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE account SET balance = ?, last_txn_seq = ? WHERE account_no = ?")) {
            ps.setLong(1, balance);
            ps.setInt(2, txnSeq);
            ps.setString(3, accountNo);
            ps.executeUpdate();
        }
        long txnNo;
        try (PreparedStatement ps = conn.prepareStatement("SELECT txn_seq.NEXTVAL FROM dual");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            txnNo = rs.getLong(1);
        }
        try (PreparedStatement ps = conn.prepareStatement("""
                INSERT INTO txn_history
                    (txn_no, account_no, txn_seq, biz_date, txn_type, channel, amount, balance_after, memo)
                VALUES (?, ?, ?, ?, ?, '09', ?, ?, ?)
                """)) {
            ps.setLong(1, txnNo);
            ps.setString(2, accountNo);
            ps.setInt(3, txnSeq);
            ps.setDate(4, Date.valueOf(payDate));
            ps.setString(5, TxnType.INTEREST.code());
            ps.setLong(6, interest);
            ps.setLong(7, balance);
            ps.setString(8, "결산이자 " + baseDate);
            ps.executeUpdate();
        }
        return txnNo;
    }

    private void insertSettle(Connection conn, String accountNo, LocalDate baseDate, LocalDate from, LocalDate to,
                              long jeoksu, long interest, Long txnNo) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("""
                INSERT INTO interest_settle
                    (account_no, base_date, from_date, to_date, days, jeoksu, interest, txn_no)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """)) {
            ps.setString(1, accountNo);
            ps.setDate(2, Date.valueOf(baseDate));
            ps.setDate(3, Date.valueOf(from));
            ps.setDate(4, Date.valueOf(to));
            ps.setLong(5, to.toEpochDay() - from.toEpochDay());
            ps.setLong(6, jeoksu);
            ps.setLong(7, interest);
            if (txnNo == null) {
                ps.setNull(8, java.sql.Types.NUMERIC);
            } else {
                ps.setLong(8, txnNo);
            }
            ps.executeUpdate();
        }
    }
}
