package com.example.rule;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 소멸시효가 완성된 예금을 휴면예금으로 바꾸고, 통지 기준을 지킨 경우에만 휴면계정에 출연한다.
 *
 * <p>금융 업무 규정 실습 8편 "Java로 휴면예금 출연하기" 절에서 쓴다.
 *
 * <p>소멸시효 완성 여부는 v_dormant 뷰에서, 통지 기준(30만원 이상이면 출연 1개월 전 통지)은 dormant_contribution 테이블의 CHECK 제약 조건으로 검사한다.
 *
 * <p>실행: {@code ./gradlew -q dormant}. 먼저 {@code db/32_protection.sql}, {@code db/33_protection_data.sql} 을 실행해 둔다. 다시 실행하려면 {@code db/35_reset_protection.sql} 로 지운 뒤 32번부터 다시 실행한다.
 *
 * <p>환경 변수: {@code DB_URL}(기본값 {@code jdbc:oracle:thin:@//localhost:1521/FREEPDB1}), {@code DB_USER}(기본값 rulebook), {@code DB_PASSWORD}(기본값은 실습용 비밀번호).
 */
public class DormantDemo {

    // v_dormant(소멸시효가 완성된 정상 계좌)에 있는 계좌를 한 번에 휴면 상태로 바꾼다
    private static final String MARK = """
            UPDATE prot_account SET status = '휴면'
             WHERE status = '정상' AND acct_no IN (SELECT acct_no FROM v_dormant)
            """;

    // 원권리자에게 통지한 날짜와 방법을 남긴다. 실습에서는 방법을 우편으로 고정한다
    private static final String NOTIFY = """
            INSERT INTO dormant_notice (acct_no, notified_on, method)
            VALUES (?, TO_DATE(?, 'YYYY-MM-DD'), '우편')
            """;

    // 휴면 상태인 계좌만 출연 상태로 바꾼다
    private static final String TO_CONTRIBUTED = """
            UPDATE prot_account SET status = '출연' WHERE acct_no = ? AND status = '휴면'
            """;

    // 통지일은 통지 기록에서 읽는다. 통지 기준은 CHECK 제약 조건이 검사한다
    private static final String CONTRIBUTE = """
            INSERT INTO dormant_contribution (acct_no, amount, notified_on, contributed_on)
            SELECT a.acct_no, a.principal + a.interest,
                   (SELECT MAX(n.notified_on) FROM dormant_notice n WHERE n.acct_no = a.acct_no),
                   TO_DATE(?, 'YYYY-MM-DD')
              FROM prot_account a WHERE a.acct_no = ?
            """;

    public static void main(String[] args) throws Exception {
        String url = System.getenv().getOrDefault("DB_URL", "jdbc:oracle:thin:@//localhost:1521/FREEPDB1");
        String user = System.getenv().getOrDefault("DB_USER", "rulebook");
        String password = System.getenv().getOrDefault("DB_PASSWORD", "rulebook123");

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            conn.setAutoCommit(false);

            // 1. 소멸시효가 완성된 계좌를 찾아 휴면 상태로 바꾼다
            printDormant(conn);
            try (PreparedStatement ps = conn.prepareStatement(MARK)) {
                System.out.println("휴면 처리: " + ps.executeUpdate() + "건");
            }
            conn.commit();

            // 2. 30만원 미만은 통지 없이 출연할 수 있다
            contribute(conn, "000006 출연(250,000원, 통지 없음)", "120-004-000006", "2026-12-09");
            // 3. 30만원 이상은 출연 1개월 전에 통지해야 한다
            contribute(conn, "000007 출연(5,000,000원, 통지 없음)", "120-004-000007", "2026-12-09");
            notify(conn, "000007 통지", "120-004-000007", "2026-12-09");
            contribute(conn, "000007 출연(통지 11일 뒤)", "120-004-000007", "2026-12-20");
            contribute(conn, "000007 출연(통지 1개월 뒤)", "120-004-000007", "2027-01-09");
            // 4. 소멸시효가 완성되지 않은 계좌는 출연할 수 없다
            contribute(conn, "000008 출연(시효 미완성)", "120-004-000008", "2027-01-09");
        }
    }

    private static void printDormant(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("""
                SELECT acct_no, amount, start_date, expire_date, notice_required FROM v_dormant ORDER BY acct_no""");
             ResultSet rs = ps.executeQuery()) {
            System.out.println("계좌               금액   기산일      시효 완성일  통지 필요");
            while (rs.next()) {
                System.out.printf("%s %,10d  %s  %s   %s%n", rs.getString(1), rs.getLong(2),
                        rs.getDate(3), rs.getDate(4), rs.getString(5));
            }
        }
    }

    private static void notify(Connection conn, String label, String acct, String date) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(NOTIFY)) {
            ps.setString(1, acct);
            ps.setString(2, date);
            ps.executeUpdate();
            conn.commit();
            System.out.println(label + ": 처리");
        }
    }

    /** 휴면 상태인 계좌를 출연 상태로 바꾸고 출연 기록을 넣는다. 출연 기록이 제약 조건에 걸리면 계좌 상태도 함께 되돌린다. */
    private static void contribute(Connection conn, String label, String acct, String date) {
        try (PreparedStatement upd = conn.prepareStatement(TO_CONTRIBUTED);
             PreparedStatement ins = conn.prepareStatement(CONTRIBUTE)) {
            upd.setString(1, acct);
            // 휴면 상태가 아닌 계좌는 한 건도 바뀌지 않는다
            if (upd.executeUpdate() == 0) {
                conn.rollback();
                System.out.println(label + ": 휴면 상태가 아니어서 거절");
                return;
            }
            ins.setString(1, date);
            ins.setString(2, acct);
            ins.executeUpdate();
            conn.commit();
            System.out.println(label + ": 처리");
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
                // 연결이 끊긴 경우는 무시한다
            }
            System.out.println(label + ": 실패 " + e.getMessage().lines().findFirst().orElse(""));
        }
    }
}
