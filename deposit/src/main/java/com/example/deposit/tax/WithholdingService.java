package com.example.deposit.tax;

import com.example.deposit.txn.TxnType;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * 이자 거래 바로 뒤에 원천징수 거래와 세금 내역을 등록한다.
 * 호출하는 서비스의 트랜잭션 안에서 실행하고, 계좌의 잔액과 거래 순번은 호출한 쪽이 바꾼다.
 */
public class WithholdingService {

    /** 원천징수 결과. txnSeq 와 balanceAfter 는 원천징수 거래의 순번과 거래 뒤 잔액이다. */
    public record Posted(WithholdingTax.Result tax, int txnSeq, long balanceAfter) {
    }

    /**
     * @param txnSeq        원천징수 거래에 줄 계좌 거래 순번(이자 거래 순번 + 1)
     * @param balanceBefore 이자를 더한 뒤의 잔액
     */
    public Posted withhold(Connection conn, String accountNo, long interestTxnNo, long interest, int txnSeq,
                           long balanceBefore, LocalDate bizDate, String channel) throws SQLException {
        WithholdingTax.Result tax = WithholdingTax.compute(interest);
        if (tax.total() == 0) {
            return new Posted(tax, txnSeq - 1, balanceBefore);
        }
        long balanceAfter = balanceBefore - tax.total();
        long taxTxnNo;
        try (PreparedStatement ps = conn.prepareStatement("SELECT txn_seq.NEXTVAL FROM dual");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            taxTxnNo = rs.getLong(1);
        }
        try (PreparedStatement ps = conn.prepareStatement("""
                INSERT INTO txn_history
                    (txn_no, account_no, txn_seq, biz_date, txn_type, channel, amount, balance_after, memo)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""")) {
            ps.setLong(1, taxTxnNo);
            ps.setString(2, accountNo);
            ps.setInt(3, txnSeq);
            ps.setDate(4, Date.valueOf(bizDate));
            ps.setString(5, TxnType.WITHHOLD.code());
            ps.setString(6, channel);
            ps.setLong(7, tax.total());
            ps.setLong(8, balanceAfter);
            ps.setString(9, "이자소득세 " + tax.incomeTax() + " 지방소득세 " + tax.localTax());
            ps.executeUpdate();
        }
        try (PreparedStatement ps = conn.prepareStatement("""
                INSERT INTO interest_tax
                    (tax_txn_no, interest_txn_no, account_no, biz_date, interest,
                     income_tax_rate, income_tax, local_tax)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)""")) {
            ps.setLong(1, taxTxnNo);
            ps.setLong(2, interestTxnNo);
            ps.setString(3, accountNo);
            ps.setDate(4, Date.valueOf(bizDate));
            ps.setLong(5, interest);
            ps.setBigDecimal(6, WithholdingTax.INCOME_TAX_RATE);
            ps.setLong(7, tax.incomeTax());
            ps.setLong(8, tax.localTax());
            ps.executeUpdate();
        }
        return new Posted(tax, txnSeq, balanceAfter);
    }
}
