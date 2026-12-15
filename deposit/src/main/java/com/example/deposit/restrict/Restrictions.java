package com.example.deposit.restrict;

import com.example.deposit.account.DepositException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 해제하지 않은 계좌 제한을 읽고 지급 가능 금액을 계산한다.
 * 출금과 해지를 처리하는 서비스가 계좌 행을 잠근 뒤, 같은 커넥션으로 호출한다.
 */
public final class Restrictions {

    private Restrictions() {
    }

    /** 해제하지 않은 제한 하나. amount 는 계좌 전부 제한이면 0이다. */
    public record Active(long restrictionNo, String type, String name, boolean wholeAccount, long amount) {
    }

    public static List<Active> active(Connection conn, String accountNo) throws SQLException {
        String sql = """
                SELECT r.restriction_no, r.restrict_type, t.name, t.scope, NVL(r.amount, 0)
                  FROM account_restriction r
                  JOIN restriction_type t ON t.restrict_type = r.restrict_type
                 WHERE r.account_no = ?
                   AND r.release_date IS NULL
                 ORDER BY r.restriction_no""";
        List<Active> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Active(rs.getLong(1), rs.getString(2), rs.getString(3),
                            "A".equals(rs.getString(4)), rs.getLong(5)));
                }
            }
        }
        return list;
    }

    /** 잔액에서 지급할 수 있는 금액. 계좌 전부 제한이 하나라도 있으면 0이다. */
    public static long payable(long balance, List<Active> active) {
        long limited = 0;
        for (Active a : active) {
            if (a.wholeAccount()) {
                return 0;
            }
            limited += a.amount();
        }
        return Math.max(balance - limited, 0);
    }

    /** 출금 요청이 지급 가능 금액을 넘으면 거절한다. */
    public static void checkWithdraw(Connection conn, String accountNo, long balance, long amount)
            throws SQLException {
        List<Active> active = active(conn, accountNo);
        if (active.isEmpty()) {
            return;
        }
        for (Active a : active) {
            if (a.wholeAccount()) {
                throw new DepositException("E906", "지급이 정지된 계좌입니다: " + a.name());
            }
        }
        long payable = payable(balance, active);
        if (amount > payable) {
            throw new DepositException("E906", String.format(
                    "지급 가능 금액을 넘습니다. 잔액 %,d원, 제한 금액 %,d원, 지급 가능 %,d원, 출금 요청 %,d원",
                    balance, balance - payable, payable, amount));
        }
    }

    /** 해제하지 않은 제한이 있으면 해지를 거절한다. */
    public static void checkClose(Connection conn, String accountNo) throws SQLException {
        List<Active> active = active(conn, accountNo);
        if (!active.isEmpty()) {
            throw new DepositException("E907", "해제하지 않은 제한이 있어 해지할 수 없습니다: "
                    + String.join(", ", active.stream().map(Active::name).toList()));
        }
    }
}
