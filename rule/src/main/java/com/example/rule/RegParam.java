package com.example.rule;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * 규정 수치를 기준일에 맞춰 reg_param 테이블에서 읽는다.
 *
 * <p>금융 업무 규정 실습 1편 "Java로 기준일의 값 읽기" 절에서 만들고, 2편과 4편에서도 쓴다.
 *
 * <p>규정 수치를 코드에 적지 않고 적용 기간과 함께 테이블에 두면, 수치가 바뀌어도 과거 거래를 그때의 값으로 판정할 수 있다.
 *
 * <p>혼자 실행하지 않는다. {@code CtrThresholdCheck}, {@code RealNameCheckPolicy}, {@code CtrBatch} 에서 쓴다. 먼저 {@code db/02_reg_tables.sql}, {@code db/03_reg_data.sql} 을 실행해 둔다.
 */
public final class RegParam {

    // 기준일이 적용 시작일과 종료일 사이인 행을 고른다.
    // 종료일(eff_to)이 비어 있으면 끝이 정해지지 않은 값으로 본다.
    private static final String SQL = """
            SELECT param_value, article
              FROM reg_param
             WHERE param_code = ?
               AND ? BETWEEN eff_from AND NVL(eff_to, DATE '9999-12-31')
            """;

    private final Connection conn;

    public RegParam(Connection conn) {
        this.conn = conn;
    }

    /** 규정 수치와 그 근거 조문. */
    public record Value(long amount, String article) {}

    /** 기준일에 적용할 값을 읽는다. 값이 없거나 둘 이상이면 예외를 던진다. */
    public Value valueAt(String code, LocalDate baseDate) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL)) {
            ps.setString(1, code);
            ps.setDate(2, Date.valueOf(baseDate));
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalStateException(code + ": " + baseDate + "에 적용할 값이 없습니다");
                }
                Value value = new Value(rs.getLong(1), rs.getString(2));
                // 적용 기간이 겹치는 행이 있으면 어느 값이 맞는지 알 수 없으므로 오류로 처리한다
                if (rs.next()) {
                    throw new IllegalStateException(code + ": " + baseDate + "에 적용할 값이 둘 이상입니다");
                }
                return value;
            }
        }
    }
}
