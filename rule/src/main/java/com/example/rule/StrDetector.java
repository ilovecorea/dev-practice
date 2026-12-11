package com.example.rule;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * 탐지 규칙을 기준일의 거래에 적용해 의심거래 검토 건(str_case)을 만든다.
 *
 * <p>금융 업무 규정 실습 5편 "Java로 탐지하고 판단하기" 절에서 쓴다.
 *
 * <p>규칙의 수치(param1, param2)는 str_rule 테이블에서 읽고, 규칙마다 탐지 SQL을 하나씩 둔다. 탐지 결과는 보고 대상이 아니라 사람이 검토할 후보다.
 *
 * <p>혼자 실행하지 않는다. {@code StrDemo} 에서 쓴다({@code ./gradlew -q str}). STR-R03은 4편의 cash_tx, aml_policy, reg_param 테이블을 읽는다.
 */
public final class StrDetector {

    // STR-R01: 기준일에 param2 이상 입금하고, 같은 날 입금액의 param1% 이상을 출금한 계좌
    private static final String R01 = """
            SELECT party_key, acct_no,
                   '입금 ' || TO_CHAR(in_amt, 'FM999,999,999,999') || '원, 당일 출금 '
                          || TO_CHAR(out_amt, 'FM999,999,999,999') || '원' AS detail
              FROM (SELECT party_key, acct_no,
                           SUM(CASE WHEN tx_type = '입금' THEN amount ELSE 0 END) AS in_amt,
                           SUM(CASE WHEN tx_type = '출금' THEN amount ELSE 0 END) AS out_amt
                      FROM acct_tx
                     WHERE tx_date = ?
                     GROUP BY party_key, acct_no)
             WHERE in_amt >= ? AND out_amt >= in_amt * ? / 100
            """;

    // STR-R02: 기준일까지 param2일 동안의 출금 합계가 같은 기간 평균 잔액의 param1배 이상인 계좌
    // tx_date > 기준일 - param2 이므로 기준일을 포함해 param2일 동안을 본다.
    private static final String R02 = """
            SELECT party_key, acct_no,
                   TO_CHAR(param2) || '일 출금 ' || TO_CHAR(out_amt, 'FM999,999,999,999') || '원, 평균 잔액 '
                          || TO_CHAR(avg_bal, 'FM999,999,999,999') || '원' AS detail
              FROM (SELECT party_key, acct_no, ? AS param2,
                           SUM(CASE WHEN tx_type = '출금' THEN amount ELSE 0 END) AS out_amt,
                           ROUND(AVG(balance_after)) AS avg_bal
                      FROM acct_tx
                     WHERE tx_date > ? - ? AND tx_date <= ?
                     GROUP BY party_key, acct_no)
             WHERE avg_bal > 0 AND out_amt >= avg_bal * ?
            """;

    // STR-R03: 4편의 분할거래 검토 기준(aml_policy)으로, 기준금액 바로 아래의 현금 영수가 7일 안에 3일 이상인 거래자
    // 하루 합계가 기준금액의 SPLIT_LOWER_PCT% 이상이고 기준금액 미만인 날을 센다. 합산 제외 거래는 뺀다.
    private static final String R03 = """
            WITH daily AS (
              SELECT party_key, tx_date, SUM(amount) AS total
                FROM cash_tx
               WHERE direction = '영수' AND exclude_code IS NULL
                 AND tx_date > ? - (SELECT policy_value FROM aml_policy WHERE policy_code = 'SPLIT_DAYS')
                 AND tx_date <= ?
               GROUP BY party_key, tx_date
            )
            SELECT d.party_key, CAST(NULL AS VARCHAR2(20)) AS acct_no,
                   '기준금액 미만 현금 영수 ' || COUNT(*) || '일, 합계 '
                          || TO_CHAR(SUM(d.total), 'FM999,999,999,999') || '원' AS detail
              FROM daily d
              JOIN reg_param p ON p.param_code = 'CTR_THRESHOLD'
                              AND d.tx_date BETWEEN p.eff_from AND NVL(p.eff_to, DATE '9999-12-31')
             WHERE d.total >= p.param_value * (SELECT policy_value FROM aml_policy WHERE policy_code = 'SPLIT_LOWER_PCT') / 100
               AND d.total <  p.param_value
             GROUP BY d.party_key
            HAVING COUNT(*) >= (SELECT policy_value FROM aml_policy WHERE policy_code = 'SPLIT_COUNT')
            """;

    // 같은 거래자, 규칙, 기준일의 검토 건이 이미 있으면 만들지 않는다
    private static final String INSERT_CASE = """
            INSERT INTO str_case (party_key, acct_no, rule_code, detected_on, detail)
            SELECT ?, ?, ?, ?, ? FROM dual
             WHERE NOT EXISTS (SELECT 1 FROM str_case
                                WHERE party_key = ? AND rule_code = ? AND detected_on = ?)
            """;

    private final Connection conn;

    public StrDetector(Connection conn) {
        this.conn = conn;
    }

    /** 사용 중인 규칙을 모두 적용하고, 새로 만든 검토 건 수를 돌려준다. */
    public int detect(LocalDate baseDate) throws SQLException {
        Date d = Date.valueOf(baseDate);
        int created = 0;
        try (PreparedStatement rules = conn.prepareStatement(
                "SELECT rule_code, param1, param2 FROM str_rule WHERE use_yn = 'Y' ORDER BY rule_code");
             ResultSet r = rules.executeQuery()) {
            while (r.next()) {
                String code = r.getString(1);
                double p1 = r.getDouble(2);
                double p2 = r.getDouble(3);
                // 규칙마다 SQL의 바인드 변수 순서가 다르므로, 순서에 맞춰 기준일과 수치를 넘긴다
                PreparedStatement ps = switch (code) {
                    case "STR-R01" -> prepare(R01, d, p2, p1);
                    case "STR-R02" -> prepare(R02, p2, d, p2, d, p1);
                    case "STR-R03" -> prepare(R03, d, d);
                    default -> throw new IllegalStateException(code + ": 탐지 SQL이 없습니다");
                };
                try (ps; ResultSet hit = ps.executeQuery()) {
                    while (hit.next()) {
                        created += insertCase(hit.getString(1), hit.getString(2), code, d, hit.getString(3));
                    }
                }
            }
        }
        return created;
    }

    private PreparedStatement prepare(String sql, Object... params) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
        return ps;
    }

    /** 검토 건을 넣고 넣은 건수(0 또는 1)를 돌려준다. */
    private int insertCase(String party, String acct, String code, Date d, String detail) throws SQLException {
        try (PreparedStatement ps = prepare(INSERT_CASE, party, acct, code, d, detail, party, code, d)) {
            return ps.executeUpdate();
        }
    }
}
