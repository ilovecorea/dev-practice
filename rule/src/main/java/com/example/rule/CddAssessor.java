package com.example.rule;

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

/**
 * 위험 요소로 고객의 위험등급을 정하고, 등급별 확인 항목이 모두 제공되었는지 판정한다.
 *
 * <p>금융 업무 규정 실습 3편 "Java로 위험등급 판정하고 계좌 개설하기" 절에서 쓴다.
 *
 * <p>위험 요소의 등급, 등급별 확인 항목, 재확인 주기는 코드에 적지 않고 cdd_factor, cdd_item_rule, cdd_policy 테이블에서 읽는다.
 *
 * <p>혼자 실행하지 않는다. {@code CddDemo} 에서 쓴다({@code ./gradlew -q cdd}).
 */
public final class CddAssessor {

    // 위험등급을 낮은 것부터 적은 목록. 뒤에 있을수록 높은 등급이다
    private static final List<String> ORDER = List.of("낮음", "보통", "높음");

    private final Connection conn;

    public CddAssessor(Connection conn) {
        this.conn = conn;
    }

    /** 위험 요소 하나의 등급(level)과 그 근거(basis). */
    public record Factor(String type, String code, String level, String basis) {}

    /** 판정 결과. missing은 제공되지 않은 확인 항목의 이름이고, 하나라도 있으면 고객확인을 거절한다. */
    public record Result(String grade, List<Factor> factors, List<String> missing, LocalDate nextReview) {
        public boolean accepted() {
            return missing.isEmpty();
        }
    }

    /** 국가, 고객유형, 상품의 위험 요소로 등급을 정하고, 그 등급의 확인 항목이 모두 제공되었는지 본다. */
    public Result assess(String country, String custClass, String product,
                         Map<String, String> provided, LocalDate baseDate) throws SQLException {
        List<Factor> factors = List.of(
                factor("국가", country), factor("고객유형", custClass), factor("상품", product));
        // 위험 요소 가운데 가장 높은 등급을 고객의 위험등급으로 한다
        String grade = factors.stream().map(Factor::level)
                .max((a, b) -> ORDER.indexOf(a) - ORDER.indexOf(b)).orElseThrow();
        // 등급별 확인 항목(cdd_item_rule) 가운데 값이 없거나 빈 항목을 모은다
        List<String> missing = new ArrayList<>();
        for (Map.Entry<String, String> item : requiredItems(grade).entrySet()) {
            String value = provided.get(item.getKey());
            if (value == null || value.isBlank()) {
                missing.add(item.getValue());
            }
        }
        // 고객확인을 마친 경우에만 등급별 재확인 주기(개월)를 더해 다음 고객확인일을 정한다
        LocalDate next = missing.isEmpty() ? baseDate.plusMonths(reviewMonths(grade)) : null;
        return new Result(grade, factors, missing, next);
    }

    private Factor factor(String type, String code) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT risk_level, basis FROM cdd_factor WHERE factor_type = ? AND factor_code = ?")) {
            ps.setString(1, type);
            ps.setString(2, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException(type + " " + code + ": 등록되지 않은 위험 요소입니다");
                }
                return new Factor(type, code, rs.getString(1), rs.getString(2));
            }
        }
    }

    private Map<String, String> requiredItems(String grade) throws SQLException {
        Map<String, String> items = new LinkedHashMap<>();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT item_code, item_name FROM cdd_item_rule WHERE risk_grade = ? ORDER BY basis, item_code")) {
            ps.setString(1, grade);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.put(rs.getString(1), rs.getString(2));
                }
            }
        }
        return items;
    }

    // 재확인 주기의 정책 코드는 REVIEW_MONTHS_ 뒤에 등급 이름을 붙인 값이다
    private int reviewMonths(String grade) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT policy_value FROM cdd_policy WHERE policy_code = ?")) {
            ps.setString(1, "REVIEW_MONTHS_" + grade);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** 판정 결과와 제공된 항목을 cdd_record, cdd_item_value에 저장하고 cdd_id를 돌려준다. */
    public long save(String custNo, String country, String custClass, String product,
                     Result r, Map<String, String> provided, LocalDate baseDate) throws SQLException {
        long cddId;
        try (PreparedStatement ps = conn.prepareStatement("""
                INSERT INTO cdd_record (cust_no, country_code, cust_class, product_code, risk_grade,
                                        assessed_on, next_review, result, reason)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""", new String[] {"cdd_id"})) {
            ps.setString(1, custNo);
            ps.setString(2, country);
            ps.setString(3, custClass);
            ps.setString(4, product);
            ps.setString(5, r.grade());
            ps.setDate(6, Date.valueOf(baseDate));
            ps.setDate(7, r.nextReview() == null ? null : Date.valueOf(r.nextReview()));
            // 빠진 항목이 있으면 결과를 '거절'로 남기고, 사유에 빠진 항목의 이름을 적는다
            ps.setString(8, r.accepted() ? "완료" : "거절");
            ps.setString(9, r.accepted() ? null : "미제공: " + String.join(", ", r.missing()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                cddId = keys.getLong(1);
            }
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO cdd_item_value (cdd_id, item_code, item_value) VALUES (?, ?, ?)")) {
            for (Map.Entry<String, String> e : provided.entrySet()) {
                ps.setLong(1, cddId);
                ps.setString(2, e.getKey());
                ps.setString(3, e.getValue());
                ps.addBatch();
            }
            ps.executeBatch();
        }
        return cddId;
    }
}
