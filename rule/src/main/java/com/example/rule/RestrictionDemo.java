package com.example.rule;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 계좌에 지급정지, 압류, 질권을 등록하고, 지급 가능 금액 안에서만 지급한 뒤 제한을 해제한다.
 *
 * <p>금융 업무 규정 실습 6편 "Java로 등록, 지급, 해제하기" 절에서 쓴다.
 *
 * <p>제한 종류별 등록 조건은 trg_acct_restriction_bi 트리거에서, 지급 가능 금액은 v_payable 뷰에서 계산한다. Java 코드는 등록, 지급, 해제 문장을 실행하고 결과를 출력한다.
 *
 * <p>실행: {@code ./gradlew -q restriction}. 먼저 {@code db/23_grant_trigger.sql}, {@code db/24_restriction.sql}, {@code db/25_restriction_data.sql} 을 실행해 둔다. 다시 실행하면 같은 제한이 한 번 더 등록되므로, {@code db/27_reset_restriction.sql} 로 지운 뒤 24번, 25번을 다시 실행한다.
 *
 * <p>환경 변수: {@code DB_URL}(기본값 {@code jdbc:oracle:thin:@//localhost:1521/FREEPDB1}), {@code DB_USER}(기본값 rulebook), {@code DB_PASSWORD}(기본값은 실습용 비밀번호).
 */
public class RestrictionDemo {

    // 제한을 등록한다. 등록일은 실습 기준일로 고정했다
    private static final String REGISTER = """
            INSERT INTO acct_restriction (acct_no, type_code, amount, ref_no, reg_date)
            VALUES (?, ?, ?, ?, DATE '2026-12-09')
            """;

    // 유효한 제한만 해제한다. 해제 근거 문서가 비어 있으면 CHECK 제약 조건에 걸린다
    private static final String RELEASE = """
            UPDATE acct_restriction SET status = '해제', released_on = DATE '2026-12-10', release_doc = ?
             WHERE restr_id = ? AND status = '유효'
            """;

    // 지급 가능 금액을 넘지 않을 때만 잔액을 줄인다. 확인과 출금을 한 문장으로 처리한다
    private static final String WITHDRAW = """
            UPDATE dep_account SET balance = balance - ?
             WHERE acct_no = ?
               AND ? <= (SELECT payable FROM v_payable WHERE acct_no = ?)
            """;

    public static void main(String[] args) throws Exception {
        String url = System.getenv().getOrDefault("DB_URL", "jdbc:oracle:thin:@//localhost:1521/FREEPDB1");
        String user = System.getenv().getOrDefault("DB_USER", "rulebook");
        String password = System.getenv().getOrDefault("DB_PASSWORD", "rulebook123");

        // 자동 커밋을 끄지 않았으므로 문장마다 바로 커밋된다
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            // 1. 입출금 계좌에 법원 압류와 국세 압류가 함께 걸린 경우
            register(conn, "000001 법원 압류", "110-002-000001", "COURT_SEIZE", 2000000L, "2026타채1001");
            register(conn, "000001 국세 압류", "110-002-000001", "TAX_SEIZE", 1000000L, "체납 압류 통지 2026-301");
            // 금액 제한에 금액을 적지 않으면 트리거에서 오류가 발생한다
            register(conn, "000001 법원 압류(금액 없음)", "110-002-000001", "COURT_SEIZE", null, "2026타채1002");
            // 잔액 5,000,000원에서 압류 합계 3,000,000원을 뺀 2,000,000원까지만 지급할 수 있다
            withdraw(conn, "000001 지급 2,500,000원", "110-002-000001", 2500000L);
            withdraw(conn, "000001 지급 2,000,000원", "110-002-000001", 2000000L);

            // 2. 거치식 예금에 대출 담보로 질권을 설정하는 경우
            register(conn, "000002 질권설정", "110-002-000002", "PLEDGE", 15000000L, "예금담보대출 L-2026-0042");
            // 3. 입출금 계좌의 질권설정, 사기이용계좌 지급정지 뒤의 압류
            // 입출금 계좌의 질권설정과 지급정지 중인 계좌의 압류는 트리거에서 거절된다.
            // 계좌 전부 제한(지급정지)이 있으면 지급 가능 금액은 0이다
            register(conn, "000003 질권설정", "110-002-000003", "PLEDGE", 1000000L, "예금담보대출 L-2026-0043");
            register(conn, "000003 사기 지급정지", "110-002-000003", "FRAUD_STOP", null, "피해구제신청 2026-0815");
            register(conn, "000003 국세 압류", "110-002-000003", "TAX_SEIZE", 500000L, "체납 압류 통지 2026-302");
            withdraw(conn, "000003 지급 10,000원", "110-002-000003", 10000L);

            // 4. 법원 압류 해제: 해제 근거 문서가 없으면 해제할 수 없다
            long seize = restrId(conn, "110-002-000001", "COURT_SEIZE");
            release(conn, "000001 법원 압류 해제(근거 없음)", seize, null);
            release(conn, "000001 법원 압류 해제", seize, "압류명령 신청 취하 통지(2026타채1001)");
            withdraw(conn, "000001 지급 2,000,000원", "110-002-000001", 2000000L);

            printPayable(conn);
        }
    }

    private static void register(Connection conn, String label, String acct, String type, Long amount, String ref) {
        exec(conn, label, REGISTER, acct, type, amount, ref);
    }

    private static void release(Connection conn, String label, long id, String doc) {
        exec(conn, label, RELEASE, doc, id);
    }

    private static void withdraw(Connection conn, String label, String acct, long amount) {
        try (PreparedStatement ps = conn.prepareStatement(WITHDRAW)) {
            ps.setLong(1, amount);
            ps.setString(2, acct);
            ps.setLong(3, amount);
            ps.setString(4, acct);
            System.out.println(label + ": " + (ps.executeUpdate() == 1 ? "처리" : "지급 가능 금액 초과로 거절"));
        } catch (SQLException e) {
            System.out.println(label + ": 실패 " + firstLine(e));
        }
    }

    private static void exec(Connection conn, String label, String sql, Object... params) {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            System.out.println(label + ": " + (ps.executeUpdate() == 1 ? "처리" : "대상 없음"));
        } catch (SQLException e) {
            System.out.println(label + ": 실패 " + firstLine(e));
        }
    }

    private static String firstLine(SQLException e) {
        return e.getMessage().lines().findFirst().orElse("");
    }

    /** 계좌에 걸린 유효한 제한 가운데 종류가 같은 것의 번호를 읽는다. */
    private static long restrId(Connection conn, String acct, String type) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT restr_id FROM acct_restriction WHERE acct_no = ? AND type_code = ? AND status = '유효'")) {
            ps.setString(1, acct);
            ps.setString(2, type);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalStateException(acct + " " + type + ": 유효한 제한이 없습니다");
                }
                return rs.getLong(1);
            }
        }
    }

    private static void printPayable(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("""
                SELECT acct_no, balance, restricted_amt, whole_stop, payable FROM v_payable ORDER BY acct_no""");
             ResultSet rs = ps.executeQuery()) {
            System.out.println("계좌            잔액        금액 제한   전부 제한  지급 가능");
            while (rs.next()) {
                System.out.printf("%s %,11d %,11d   %-4s %,11d%n", rs.getString(1), rs.getLong(2), rs.getLong(3),
                        rs.getString(4), rs.getLong(5));
            }
        }
    }
}
