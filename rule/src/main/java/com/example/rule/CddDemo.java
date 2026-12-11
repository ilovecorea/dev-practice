package com.example.rule;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 고객 세 명을 고객확인한 뒤 계좌를 개설하고, 거절된 고객의 계좌 개설이 막히는지 확인한다.
 *
 * <p>금융 업무 규정 실습 3편 "Java로 위험등급 판정하고 계좌 개설하기" 절에서 쓴다.
 *
 * <p>실행: {@code ./gradlew -q cdd}. 먼저 2편의 {@code db/04_realname.sql}, {@code db/05_realname_data.sql} 과 3편의 {@code db/08_cdd.sql}, {@code db/09_cdd_data.sql} 을 실행해 둔다. 다시 실행하려면 {@code db/11_reset_cdd.sql} 로 이 프로그램에서 만든 데이터를 지운다.
 *
 * <p>환경 변수: {@code RN_ENC_KEY}, {@code RN_HASH_KEY}(둘 다 필수. 실습에서는 {@code openssl rand -base64 32} 로 만든다), {@code DB_URL}(기본값 {@code jdbc:oracle:thin:@//localhost:1521/FREEPDB1}). DB 계정은 rulebook으로 고정한다.
 */
public class CddDemo {

    // 고객확인 기준일. 다음 고객확인일은 이 날짜에서 계산한다
    private static final LocalDate BASE_DATE = LocalDate.of(2026, 12, 9);

    public static void main(String[] args) throws Exception {
        String url = System.getenv().getOrDefault("DB_URL", "jdbc:oracle:thin:@//localhost:1521/FREEPDB1");
        String encKey = System.getenv("RN_ENC_KEY");
        String hashKey = System.getenv("RN_HASH_KEY");
        if (encKey == null || hashKey == null) {
            System.err.println("RN_ENC_KEY, RN_HASH_KEY 환경 변수를 설정하세요");
            System.exit(1);
        }
        RealNameNo rn = new RealNameNo(encKey, hashKey);

        try (Connection conn = DriverManager.getConnection(url, "rulebook", "rulebook123")) {
            conn.setAutoCommit(false);
            CddAssessor cdd = new CddAssessor(conn);

            Map<String, String> basic = Map.of("NAME", "김민준", "RN", "실명번호", "ADDR", "서울시", "TEL", "010-0000-0000");

            // 1. 국내 거주 개인, 보통예금: 신원정보만 확인한다
            onboard(conn, rn, cdd, "C0011", "개인", "주민등록번호", "001301-4000011",
                    "KR", "IND", "DEMAND", basic, "110-001-000011");

            // 2. 외국의 정치적 주요인물: 추가정보까지 모두 받아 확인한다
            Map<String, String> full = new LinkedHashMap<>(basic);
            full.put("JOB", "공무원");
            full.put("PURPOSE", "급여 수령");
            full.put("FUNDS", "근로소득");
            onboard(conn, rn, cdd, "C0012", "외국인", "여권번호", "M00000012",
                    "XX", "PEP", "DEMAND", full, "110-001-000012");

            // 3. 비거주자가 거래자금의 원천을 밝히지 않으면 고객확인을 할 수 없으므로 거래를 거절한다
            Map<String, String> partial = new LinkedHashMap<>(basic);
            partial.put("JOB", "자영업");
            partial.put("PURPOSE", "투자");
            long refused = onboard(conn, rn, cdd, "C0013", "외국인", "여권번호", "M00000013",
                    "XX", "NONRES", "DEMAND", partial, "110-001-000013");

            // 4. 거절된 고객확인 기록을 '완료'로 속여 계좌를 개설하면 외래 키가 막는다
            try {
                insertAccount(conn, "110-001-000013", "C0013", checkId(conn, "C0013"), refused);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                System.out.println("C0013 계좌 개설 실패: " + e.getMessage().lines().findFirst().orElse(""));
            }
        }
    }

    /** 고객 등록, 실명확인 기록, 고객확인, 계좌 개설을 한 트랜잭션으로 처리하고 cdd_id를 돌려준다. */
    static long onboard(Connection conn, RealNameNo rn, CddAssessor cdd, String custNo, String custType,
                        String rnType, String rnValue, String country, String custClass, String product,
                        Map<String, String> provided, String acctNo) throws Exception {
        insertCustomer(conn, rn, custNo, custType, rnType, rnValue);
        long checkId = insertRnCheck(conn, custNo, custType, rnType, custType.equals("외국인") ? "여권" : "주민등록증");
        CddAssessor.Result r = cdd.assess(country, custClass, product, provided, BASE_DATE);
        long cddId = cdd.save(custNo, country, custClass, product, r, provided, BASE_DATE);
        // 고객확인을 마친 고객만 계좌를 개설한다. 거절된 고객도 고객확인 기록은 남긴다
        if (r.accepted()) {
            insertAccount(conn, acctNo, custNo, checkId, cddId);
        }
        conn.commit();

        System.out.printf("%s 위험등급 %s%n", custNo, r.grade());
        for (CddAssessor.Factor f : r.factors()) {
            System.out.printf("  %-6s %-7s %s  %s%n", f.type(), f.code(), f.level(), f.basis());
        }
        if (r.accepted()) {
            System.out.printf("  고객확인 완료, 계좌 %s 개설, 다음 고객확인 %s%n", acctNo, r.nextReview());
        } else {
            System.out.printf("  고객확인 거절(미제공: %s), 계좌 개설 안 함, 의심거래 보고 검토%n",
                    String.join(", ", r.missing()));
        }
        return cddId;
    }

    static void insertCustomer(Connection conn, RealNameNo rn, String custNo, String custType,
                               String rnType, String rnValue) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO customer (cust_no, cust_type, cust_name, rn_type, rn_enc, rn_hash, rn_masked) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
            ps.setString(1, custNo);
            ps.setString(2, custType);
            ps.setString(3, "고객" + custNo);
            ps.setString(4, rnType);
            ps.setBytes(5, rn.encrypt(rnValue));
            ps.setBytes(6, rn.hash(rnValue));
            ps.setString(7, RealNameNo.mask(rnValue));
            ps.executeUpdate();
        }
    }

    static long insertRnCheck(Connection conn, String custNo, String custType, String rnType, String idDoc)
            throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO rn_check (cust_no, cust_type, rn_type, id_doc, checked_at, checker_id, explained) VALUES (?, ?, ?, ?, ?, 'T0101', 'Y')",
                new String[] {"check_id"})) {
            ps.setString(1, custNo);
            ps.setString(2, custType);
            ps.setString(3, rnType);
            ps.setString(4, idDoc);
            ps.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getLong(1);
            }
        }
    }

    // cdd_result는 '완료'로 고정해 넣는다. account의 외래 키는 cdd_record의 (cdd_id, cust_no, result)를
    // 참조하므로, 결과가 '거절'인 기록의 cdd_id로는 행을 넣을 수 없다
    static void insertAccount(Connection conn, String acctNo, String custNo, long checkId, long cddId)
            throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO account (acct_no, cust_no, opened_at, rn_check_id, cdd_id, cdd_result) VALUES (?, ?, SYSTIMESTAMP, ?, ?, '완료')")) {
            ps.setString(1, acctNo);
            ps.setString(2, custNo);
            ps.setLong(3, checkId);
            ps.setLong(4, cddId);
            ps.executeUpdate();
        }
    }

    /** 고객의 가장 최근 실명확인 기록 번호를 읽는다. */
    static long checkId(Connection conn, String custNo) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT MAX(check_id) FROM rn_check WHERE cust_no = ?")) {
            ps.setString(1, custNo);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }
}
