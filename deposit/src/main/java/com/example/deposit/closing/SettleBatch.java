package com.example.deposit.closing;

import com.example.deposit.account.DepositException;
import com.example.deposit.settle.SettlementService;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;

/**
 * 보통예금 결산 배치. 결산 대상 계좌를 모두 읽은 뒤 계좌마다 따로 결산하므로,
 * 한 계좌가 실패해도 다른 계좌의 결산은 커밋된다. 이미 결산한 계좌는 건너뛰므로 다시 실행해도 된다.
 */
public class SettleBatch {

    /** 배치 결과. skipped 와 failed 는 오류 코드별 건수다. */
    public record Result(LocalDate baseDate, LocalDate payDate, int targets, int settled, long interest,
                         Map<String, Integer> skipped, Map<String, Integer> failed) {
    }

    private final DataSource dataSource;
    private final SettlementService settlement;
    private final BusinessCalendar calendar;

    public SettleBatch(DataSource dataSource, SettlementService settlement, BusinessCalendar calendar) {
        this.dataSource = dataSource;
        this.settlement = settlement;
        this.calendar = calendar;
    }

    public Result run(LocalDate baseDate) {
        LocalDate payDate = calendar.nextBusinessDay(baseDate);
        List<String> targets = targets(payDate);
        int settled = 0;
        long interest = 0;
        Map<String, Integer> skipped = new LinkedHashMap<>();
        Map<String, Integer> failed = new LinkedHashMap<>();
        for (String accountNo : targets) {
            try {
                interest += settlement.settle(accountNo, baseDate, payDate).interest();
                settled++;
            } catch (DepositException e) {
                // E601 이미 결산함, E602 이자 계산 기간 없음은 정상적으로 건너뛰는 계좌다.
                Map<String, Integer> to = e.code().equals("E601") || e.code().equals("E602") ? skipped : failed;
                to.merge(e.code(), 1, Integer::sum);
            }
        }
        return new Result(baseDate, payDate, targets.size(), settled, interest, skipped, failed);
    }

    /** 원가일 전에 개설한, 해지하지 않은 입출금이 자유로운 예금 계좌. */
    private List<String> targets(LocalDate payDate) {
        String sql = """
                SELECT a.account_no
                  FROM account a
                  JOIN product p ON p.product_code = a.product_code
                 WHERE p.deposit_type = 'D'
                   AND a.status = 'A'
                   AND a.open_date < ?
                 ORDER BY a.account_no""";
        List<String> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(payDate));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getString(1));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("DB 처리 중 오류", e);
        }
        return list;
    }
}
