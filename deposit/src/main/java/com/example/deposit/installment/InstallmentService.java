package com.example.deposit.installment;

import com.example.deposit.account.DepositException;
import com.example.deposit.interest.InterestCalculator;
import com.example.deposit.interest.RateRepository;
import com.example.deposit.restrict.Restrictions;
import com.example.deposit.tax.WithholdingService;
import com.example.deposit.time.TimeDepositService;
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

/** 정기적금의 회차 납입과 해지. 이자는 저축금마다 입금일부터 계산한다(적립식예금약관 제6조). */
public class InstallmentService {

    private final DataSource dataSource;
    private final RateRepository rates;
    private final WithholdingService withholding;

    public InstallmentService(DataSource dataSource) {
        this(dataSource, null);
    }

    /** withholding 을 넘기면 해지이자에서 세금을 원천징수한다(9편). */
    public InstallmentService(DataSource dataSource, WithholdingService withholding) {
        this.dataSource = dataSource;
        this.rates = new RateRepository(dataSource);
        this.withholding = withholding;
    }

    private record Account(String productCode, String depositType, String status, long balance, int lastTxnSeq,
                           LocalDate openDate, LocalDate maturityDate, BigDecimal contractRate, Long monthlyAmount) {
        int term() {
            return TimeDepositService.termMonths(openDate, maturityDate);
        }
    }

    /** 납입 한 건. */
    public record Payment(int roundNo, LocalDate dueDate, LocalDate paidDate, long amount) {
    }

    /** 개설일에 월저축금과 약정이율을 정하고 1회차를 입금한다. 약정이율을 돌려준다. */
    public BigDecimal start(String accountNo, long monthlyAmount, String channel, LocalDate bizDate) {
        if (monthlyAmount <= 0) {
            throw new DepositException("E404", "거래 금액이 올바르지 않습니다: " + monthlyAmount);
        }
        return inTransaction(conn -> {
            Account a = lockAccount(conn, accountNo);
            if (a.monthlyAmount() != null) {
                throw new DepositException("E801", "이미 월저축금을 정한 정기적금입니다: " + accountNo);
            }
            if (!bizDate.equals(a.openDate())) {
                throw new DepositException("E802", "1회차는 개설일에 입금합니다: 개설일 " + a.openDate());
            }
            BigDecimal rate = rates.rateOn(a.productCode(), 'B', a.term(), a.openDate());
            try (PreparedStatement ps = conn.prepareStatement("""
                    UPDATE account SET term_month = ?, contract_rate = ?, monthly_amount = ?
                     WHERE account_no = ?""")) {
                ps.setInt(1, a.term());
                ps.setBigDecimal(2, rate);
                ps.setLong(3, monthlyAmount);
                ps.setString(4, accountNo);
                ps.executeUpdate();
            }
            Account started = new Account(a.productCode(), a.depositType(), a.status(), a.balance(), a.lastTxnSeq(),
                    a.openDate(), a.maturityDate(), rate, monthlyAmount);
            payNext(conn, accountNo, started, channel, bizDate);
            return rate;
        });
    }

    /** 다음 회차의 월저축금을 입금한다. */
    public Payment pay(String accountNo, String channel, LocalDate bizDate) {
        return inTransaction(conn -> {
            Account a = lockAccount(conn, accountNo);
            if (a.monthlyAmount() == null) {
                throw new DepositException("E803", "월저축금을 정하지 않은 정기적금입니다: " + accountNo);
            }
            return payNext(conn, accountNo, a, channel, bizDate);
        });
    }

    private Payment payNext(Connection conn, String accountNo, Account a, String channel, LocalDate bizDate)
            throws SQLException {
        if (!bizDate.isBefore(a.maturityDate())) {
            throw new DepositException("E804", "만기일부터는 입금할 수 없습니다: 만기일 " + a.maturityDate());
        }
        int round = payments(conn, accountNo).size() + 1;
        if (round > a.term()) {
            throw new DepositException("E805", "모든 회차를 입금했습니다: " + a.term() + "회");
        }
        LocalDate due = a.openDate().plusMonths(round - 1);
        long amount = a.monthlyAmount();
        long balanceAfter = a.balance() + amount;
        int seq = a.lastTxnSeq() + 1;
        long txnNo = insertHistory(conn, accountNo, seq, bizDate, TxnType.DEPOSIT, channel, amount, balanceAfter,
                "적금 " + round + "회차");
        try (PreparedStatement ps = conn.prepareStatement("""
                UPDATE account SET balance = ?, last_txn_seq = ?, last_txn_date = ?
                 WHERE account_no = ?""")) {
            ps.setLong(1, balanceAfter);
            ps.setInt(2, seq);
            ps.setDate(3, Date.valueOf(bizDate));
            ps.setString(4, accountNo);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = conn.prepareStatement("""
                INSERT INTO installment_payment (account_no, round_no, due_date, paid_date, amount, txn_no)
                VALUES (?, ?, ?, ?, ?, ?)""")) {
            ps.setString(1, accountNo);
            ps.setInt(2, round);
            ps.setDate(3, Date.valueOf(due));
            ps.setDate(4, Date.valueOf(bizDate));
            ps.setLong(5, amount);
            ps.setLong(6, txnNo);
            ps.executeUpdate();
        }
        return new Payment(round, due, bizDate, amount);
    }

    /** 정기적금을 해지한다. 원금과 이자를 모두 지급하고 계좌를 해지 상태로 바꾼다. */
    public InstallmentCloseResult close(String accountNo, String channel, LocalDate payDate) {
        return inTransaction(conn -> {
            Account a = lockAccount(conn, accountNo);
            Restrictions.checkClose(conn, accountNo);
            List<Payment> paid = payments(conn, accountNo);
            if (paid.isEmpty()) {
                throw new DepositException("E803", "입금한 회차가 없는 정기적금입니다: " + accountNo);
            }
            long principal = paid.stream().mapToLong(Payment::amount).sum();
            List<InstallmentCloseResult.Line> lines = new ArrayList<>();
            String closeType;
            long contractInterest = 0;
            long actualInterest;
            long afterInterest = 0;
            long interest;

            if (payDate.isBefore(a.maturityDate()) || paid.size() < a.term()) {
                // 제6조 제3항 후단과 제4항: 저축금마다 입금일부터 지급일 전날까지 중도해지이율
                closeType = payDate.isBefore(a.maturityDate()) ? "중도해지" : "미납 만기해지";
                BigDecimal rate = rates.rateOn(a.productCode(), 'E', 0, a.openDate());
                BigDecimal sum = BigDecimal.ZERO;
                for (Payment p : paid) {
                    InstallmentCloseResult.Line l = line(p.roundNo(), p.amount(), p.paidDate(), payDate, rate);
                    lines.add(l);
                    sum = sum.add(l.exact());
                }
                actualInterest = InterestCalculator.toWon(sum);
                interest = actualInterest;
            } else {
                // 제4조, 제6조 제1항과 제2항: 저축금마다 입금일부터 만기일 전날까지 약정이율, 계약금액 안에서
                BigDecimal contractSum = BigDecimal.ZERO;
                BigDecimal actualSum = BigDecimal.ZERO;
                for (Payment p : paid) {
                    contractSum = contractSum.add(InterestCalculator.exact(p.amount(), a.contractRate(),
                            InterestCalculator.days(p.dueDate(), a.maturityDate())));
                    InstallmentCloseResult.Line l = line(p.roundNo(), p.amount(), p.paidDate(), a.maturityDate(),
                            a.contractRate());
                    lines.add(l);
                    actualSum = actualSum.add(l.exact());
                }
                contractInterest = InterestCalculator.toWon(contractSum);
                actualInterest = InterestCalculator.toWon(actualSum);
                interest = Math.min(contractInterest, actualInterest);
                closeType = "만기해지";
                if (payDate.isAfter(a.maturityDate())) {
                    // 제6조 제3항 전단: 만기지급금에 만기일부터 지급일 전날까지 만기후 이율
                    closeType = "만기후해지";
                    BigDecimal rate = rates.rateOn(a.productCode(), 'A', 0, a.openDate());
                    long maturityPay = principal + interest;
                    afterInterest = InterestCalculator.interest(maturityPay, rate,
                            InterestCalculator.days(a.maturityDate(), payDate));
                    interest += afterInterest;
                }
            }
            long payAmount = principal + interest;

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
            return new InstallmentCloseResult(closeType, lines, principal, contractInterest, actualInterest,
                    afterInterest, interest, payAmount);
        });
    }

    private static InstallmentCloseResult.Line line(int round, long amount, LocalDate from, LocalDate to,
                                                    BigDecimal rate) {
        long days = InterestCalculator.days(from, to);
        return new InstallmentCloseResult.Line(round, from, to, days, rate,
                InterestCalculator.exact(amount, rate, days));
    }

    private List<Payment> payments(Connection conn, String accountNo) throws SQLException {
        List<Payment> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("""
                SELECT round_no, due_date, paid_date, amount
                  FROM installment_payment
                 WHERE account_no = ?
                 ORDER BY round_no""")) {
            ps.setString(1, accountNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Payment(rs.getInt(1), rs.getDate(2).toLocalDate(), rs.getDate(3).toLocalDate(),
                            rs.getLong(4)));
                }
            }
        }
        return list;
    }

    private Account lockAccount(Connection conn, String accountNo) throws SQLException {
        String sql = """
                SELECT a.product_code, p.deposit_type, a.status, a.balance, a.last_txn_seq,
                       a.open_date, a.maturity_date, a.contract_rate, a.monthly_amount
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
                long monthly = rs.getLong(9);
                Long monthlyAmount = rs.wasNull() ? null : monthly;
                Account a = new Account(rs.getString(1), rs.getString(2), rs.getString(3), rs.getLong(4),
                        rs.getInt(5), rs.getDate(6).toLocalDate(), rs.getDate(7) == null ? null
                        : rs.getDate(7).toLocalDate(), rs.getBigDecimal(8), monthlyAmount);
                if (!"S".equals(a.depositType())) {
                    throw new DepositException("E403", "정기적금 계좌가 아닙니다: " + accountNo);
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
        long txnNo;
        try (PreparedStatement ps = conn.prepareStatement("SELECT txn_seq.NEXTVAL FROM dual");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            txnNo = rs.getLong(1);
        }
        try (PreparedStatement ps = conn.prepareStatement("""
                INSERT INTO txn_history
                    (txn_no, account_no, txn_seq, biz_date, txn_type, channel, amount, balance_after, memo)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""")) {
            ps.setLong(1, txnNo);
            ps.setString(2, accountNo);
            ps.setInt(3, txnSeq);
            ps.setDate(4, Date.valueOf(bizDate));
            ps.setString(5, type.code());
            ps.setString(6, channel);
            ps.setLong(7, amount);
            ps.setLong(8, balanceAfter);
            ps.setString(9, memo);
            ps.executeUpdate();
        }
        return txnNo;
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
