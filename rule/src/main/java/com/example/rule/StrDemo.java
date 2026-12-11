package com.example.rule;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * 의심거래 후보를 탐지하고, 분석 담당자의 분석과 보고책임자의 판단을 거쳐 보고 또는 종결한다.
 *
 * <p>금융 업무 규정 실습 5편 "Java로 탐지하고 판단하기" 절에서 쓴다.
 *
 * <p>검토 건의 상태는 탐지, 분석, 보고 또는 종결 순서로 바뀐다. 작성자와 판단자의 분리, 판단 근거 기록은 str_case 테이블의 CHECK 제약 조건으로 검사한다.
 *
 * <p>실행: {@code ./gradlew -q str}. 먼저 4편의 {@code db/12_ctr.sql}, {@code db/13_ctr_data.sql} 과 5편의 {@code db/17_str.sql}, {@code db/18_str_data.sql} 을 실행해 둔다. 다시 실행하려면 {@code db/21_reset_str.sql} 로 지운 뒤 17번부터 다시 실행한다.
 *
 * <p>환경 변수: {@code DB_URL}(기본값 {@code jdbc:oracle:thin:@//localhost:1521/FREEPDB1}), {@code DB_USER}(기본값 rulebook), {@code DB_PASSWORD}(기본값은 실습용 비밀번호).
 */
public class StrDemo {

    // 탐지 상태의 건에 분석 담당자(작성자)와 분석 의견을 기록한다
    private static final String ANALYZE = """
            UPDATE str_case SET status = '분석', writer = ?, analysis = ?
             WHERE case_id = ? AND status = '탐지'
            """;

    // 분석 상태의 건을 보고책임자(판단자)가 판단 근거를 적어 보고하거나 종결한다
    private static final String DECIDE = """
            UPDATE str_case SET status = ?, reviewer = ?, reason = ?, decided_at = SYSTIMESTAMP
             WHERE case_id = ? AND status = '분석'
            """;

    public static void main(String[] args) throws Exception {
        String url = System.getenv().getOrDefault("DB_URL", "jdbc:oracle:thin:@//localhost:1521/FREEPDB1");
        String user = System.getenv().getOrDefault("DB_USER", "rulebook");
        String password = System.getenv().getOrDefault("DB_PASSWORD", "rulebook123");
        LocalDate baseDate = LocalDate.of(2026, 12, 9);

        // 자동 커밋을 끄지 않았으므로 문장마다 바로 커밋된다
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            int created = new StrDetector(conn).detect(baseDate);
            System.out.println("기준일 " + baseDate + " 탐지: 새 검토 건 " + created + "건");
            printCases(conn);

            long p101 = caseId(conn, "P101");
            long p103 = caseId(conn, "P103");
            long p004 = caseId(conn, "P004");

            // 1. P101: 분석 담당자 A001이 분석하고, 보고책임자 R001이 보고한다
            run(conn, "P101 분석", ANALYZE, "A001",
                    "입금 당일 96.7% 출금. 직업, 거래 목적과 맞지 않고 출금 상대방이 매번 다름", p101);
            run(conn, "P101 보고", DECIDE, "보고", "R001",
                    "입금 당일 대부분을 여러 상대방에게 출금했고, 고객이 자금 출처를 설명하지 못함", p101);

            // 2. P103: 작성자가 스스로 보고 여부를 판단하면 제약 조건 위반이 발생한다
            run(conn, "P103 분석", ANALYZE, "A001", "7일 동안 매일 같은 금액 입출금", p103);
            run(conn, "P103 종결(작성자가 판단)", DECIDE, "종결", "A001", "급여 이체 대행", p103);
            run(conn, "P103 종결", DECIDE, "종결", "R001",
                    "거래처 대금을 받아 같은 날 납품업체에 지급하는 사업용 계좌로, 거래 증빙을 확인함", p103);

            // 3. P004: 판단 근거 없이 보고하면 제약 조건 위반이 발생한다
            run(conn, "P004 분석", ANALYZE, "A002", "3일 동안 3개 지점에서 기준금액 바로 아래 현금 영수", p004);
            run(conn, "P004 보고(근거 없음)", DECIDE, "보고", "R001", null, p004);

            printCases(conn);
        }
    }

    /** UPDATE 한 건을 실행하고 결과를 출력한다. 앞 단계의 상태가 아니면 한 건도 바뀌지 않는다. */
    private static void run(Connection conn, String label, String sql, Object... params) {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            int n = ps.executeUpdate();
            System.out.println(label + ": " + (n == 1 ? "처리" : "상태가 맞지 않아 처리하지 않음"));
        } catch (SQLException e) {
            System.out.println(label + ": 실패 " + e.getMessage().lines().findFirst().orElse(""));
        }
    }

    /** 거래자의 검토 건 번호를 읽는다. 실습 데이터에서는 거래자마다 검토 건이 하나다. */
    private static long caseId(Connection conn, String party) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT case_id FROM str_case WHERE party_key = ?")) {
            ps.setString(1, party);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalStateException(party + ": 검토 건이 없습니다");
                }
                return rs.getLong(1);
            }
        }
    }

    private static void printCases(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("""
                SELECT case_id, party_key, rule_code, status, NVL(writer, '-'), NVL(reviewer, '-'), detail
                  FROM str_case ORDER BY case_id""");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                System.out.printf("  %d %-4s %-7s %-2s 작성 %-4s 판단 %-4s %s%n", rs.getLong(1), rs.getString(2),
                        rs.getString(3), rs.getString(4), rs.getString(5), rs.getString(6), rs.getString(7));
            }
        }
    }
}
