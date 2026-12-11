package com.example.rule;

import com.example.rule.InheritanceShare.Fraction;
import com.example.rule.InheritanceShare.Heir;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 예금주의 사망을 통보받아 거래를 정지하고, 상속인에게 지급 방식별 조건 안에서만 지급한다.
 *
 * <p>금융 업무 규정 실습 7편 "Java로 사망 통보와 상속예금 지급 처리하기" 절에서 쓴다.
 *
 * <p>지급 방식은 전원청구, 법정상속분, 간소화(소액 인출 간소화) 세 가지다. 방식별 조건을 UPDATE 문의 WHERE 절에 넣어, 조건에 맞을 때만 잔액을 줄이고 같은 트랜잭션에서 지급 기록을 남긴다.
 *
 * <p>실행: {@code ./gradlew -q inheritance}. 먼저 6편의 {@code db/23_grant_trigger.sql}, {@code db/24_restriction.sql}, {@code db/25_restriction_data.sql} 과 7편의 {@code db/28_inheritance.sql}, {@code db/29_inheritance_data.sql} 을 실행해 둔다. 다시 실행하려면 {@code db/31_reset_inheritance.sql} 로 지운 뒤 28번부터 다시 실행한다.
 *
 * <p>환경 변수: {@code DB_URL}(기본값 {@code jdbc:oracle:thin:@//localhost:1521/FREEPDB1}), {@code DB_USER}(기본값 rulebook), {@code DB_PASSWORD}(기본값은 실습용 비밀번호).
 */
public class InheritanceDemo {

    // 6편의 일반 지급. 사망 거래정지(DEATH)는 계좌 전부 제한이므로 거절된다
    private static final String WITHDRAW = """
            UPDATE dep_account SET balance = balance - ?
             WHERE acct_no = ?
               AND ? <= (SELECT payable FROM v_payable WHERE acct_no = ?)
            """;

    // 상속인 전원의 청구: 다른 제한을 뺀 지급 가능 금액 안에서 지급한다
    private static final String PAY_ALL = """
            UPDATE dep_account SET balance = balance - ?
             WHERE acct_no = ?
               AND ? <= (SELECT payable FROM v_inherit_payable WHERE acct_no = ?)
            """;

    // 소액 인출 간소화: 사망 통보일의 잔액 합계가 금융회사 기준 이하일 때만 지급한다
    private static final String PAY_SIMPLE = PAY_ALL + """
               AND (SELECT SUM(balance_at_report) FROM inherit_case_acct WHERE case_id = ?)
                   <= (SELECT amount FROM bank_policy WHERE policy_code = 'SIMPLE_LIMIT')
            """;

    // 법정상속분 지급: 그 상속인의 상속분에서 이미 지급한 금액을 뺀 만큼만 지급한다
    private static final String PAY_SHARE = PAY_ALL + """
               AND ? <= (SELECT share_amt - paid FROM v_heir_share
                          WHERE case_id = ? AND acct_no = ? AND heir_key = ?)
            """;

    // 누구에게 어떤 방식으로 얼마를 지급했는지와 확인한 서류를 지급 기록으로 남긴다
    private static final String RECORD = """
            INSERT INTO inherit_payment (case_id, acct_no, heir_key, method, amount, doc, paid_on)
            VALUES (?, ?, ?, ?, ?, ?, DATE '2026-12-10')
            """;

    public static void main(String[] args) throws Exception {
        String url = System.getenv().getOrDefault("DB_URL", "jdbc:oracle:thin:@//localhost:1521/FREEPDB1");
        String user = System.getenv().getOrDefault("DB_USER", "rulebook");
        String password = System.getenv().getOrDefault("DB_PASSWORD", "rulebook123");

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            conn.setAutoCommit(false);

            // 1. 잔액 합계가 소액 인출 간소화 한도 이하인 경우
            long case1 = report(conn, "P301", "2026-12-01");
            withdraw(conn, "000001 일반 지급 100,000원", "110-003-000001", 100000L);
            addHeirs(conn, case1, List.of(
                    new Heir("C11", "직계비속", false),
                    new Heir("C12", "직계비속", false)), null);
            pay(conn, "000001 간소화 C11 2,000,000원", case1, "110-003-000001", "C11", "간소화", 2000000L,
                    "C11 실명확인증표, 피상속인 가족관계증명서와 기본증명서");

            // 2. 배우자와 자녀 셋, 그 가운데 한 명이 상속을 포기한 경우
            long case2 = report(conn, "P302", "2026-12-02");
            List<Heir> heirs = List.of(
                    new Heir("S21", "배우자", false),
                    new Heir("C21", "직계비속", false),
                    new Heir("C22", "직계비속", false),
                    new Heir("C23", "직계비속", true));
            // 포기 문서 없이 등록하면 CHECK 제약 조건에 걸린다. 그래서 결정문을 넣어 다시 등록한다
            addHeirs(conn, case2, heirs, null);
            addHeirs(conn, case2, heirs, "상속포기 결정문(2026느단501)");

            // 통보일의 잔액 합계가 간소화 한도를 넘으므로 간소화 지급은 거절된다
            pay(conn, "000002 간소화 S21 10,000,000원", case2, "110-003-000002", "S21", "간소화", 10000000L,
                    "S21 실명확인증표");
            // 배우자 S21의 상속분은 3/7이다. 10,000,000원의 3/7에서 원 단위 미만을 버리면 4,285,714원이다.
            // 상속분을 모두 받은 뒤에는 1원도 더 지급하지 않는다
            pay(conn, "000002 법정상속분 S21 4,285,714원", case2, "110-003-000002", "S21", "법정상속분", 4285714L,
                    "S21 실명확인증표, 피상속인 가족관계증명서와 기본증명서");
            pay(conn, "000002 법정상속분 S21 1원", case2, "110-003-000002", "S21", "법정상속분", 1L,
                    "S21 실명확인증표");
            // 상속을 포기한 C23의 상속분은 0이므로 거절된다. C21의 상속분은 2/7이다
            pay(conn, "000002 법정상속분 C23 2,857,142원", case2, "110-003-000002", "C23", "법정상속분", 2857142L,
                    "C23 실명확인증표");
            pay(conn, "000002 법정상속분 C21 2,857,142원", case2, "110-003-000002", "C21", "법정상속분", 2857142L,
                    "C21 실명확인증표, 피상속인 가족관계증명서와 기본증명서");
            // 전원청구는 받는 상속인을 적지 않는다. 잔액을 모두 지급한 뒤의 1원은 거절된다
            pay(conn, "000003 전원청구 7,000,000원", case2, "110-003-000003", null, "전원청구", 7000000L,
                    "상속인 전원의 위임장과 인감증명서, 상속재산분할협의서");
            pay(conn, "000003 전원청구 1원", case2, "110-003-000003", null, "전원청구", 1L,
                    "상속인 전원의 위임장과 인감증명서");

            printBalance(conn);
        }
    }

    /** 사망 통보를 받아 통보일의 잔액을 남기고, 예금주의 모든 계좌에 거래정지를 등록한다. */
    private static long report(Connection conn, String owner, String deathDate) throws SQLException {
        long caseId;
        try (PreparedStatement ps = conn.prepareStatement("""
                INSERT INTO inherit_case (owner_key, death_date, reported_on)
                VALUES (?, TO_DATE(?, 'YYYY-MM-DD'), DATE '2026-12-09')""", new String[] {"case_id"})) {
            ps.setString(1, owner);
            ps.setString(2, deathDate);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                caseId = rs.getLong(1);
            }
        }
        // 통보일의 계좌별 잔액을 따로 남긴다. 간소화 한도와 상속분은 이 금액으로 계산한다
        try (PreparedStatement ps = conn.prepareStatement("""
                INSERT INTO inherit_case_acct (case_id, acct_no, balance_at_report)
                SELECT ?, acct_no, balance FROM dep_account WHERE owner_key = ?""")) {
            ps.setLong(1, caseId);
            ps.setString(2, owner);
            ps.executeUpdate();
        }
        // INSERT ... SELECT 로 넣으면 6편의 트리거에서 ORA-04091 이 발생하므로, 계좌마다 따로 등록한다
        List<String> accounts = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT acct_no FROM dep_account WHERE owner_key = ? ORDER BY acct_no")) {
            ps.setString(1, owner);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    accounts.add(rs.getString(1));
                }
            }
        }
        try (PreparedStatement ps = conn.prepareStatement("""
                INSERT INTO acct_restriction (acct_no, type_code, amount, ref_no, reg_date)
                VALUES (?, 'DEATH', NULL, ?, DATE '2026-12-09')""")) {
            for (String acct : accounts) {
                ps.setString(1, acct);
                ps.setString(2, owner + " 사망 통보(" + deathDate + " 사망)");
                ps.executeUpdate();
            }
        }
        conn.commit();
        System.out.println(owner + " 사망 통보: 계좌 " + accounts.size() + "개 거래정지");
        return caseId;
    }

    /** 상속인과 법정상속분을 등록한다. 포기한 상속인이 있는데 포기 문서가 없으면 실패한다. */
    private static void addHeirs(Connection conn, long caseId, List<Heir> heirs, String renounceDoc) {
        Map<String, Fraction> share = InheritanceShare.compute(heirs);
        try (PreparedStatement ps = conn.prepareStatement("""
                INSERT INTO inherit_heir (case_id, heir_key, relation, renounced, renounce_doc, share_num, share_den)
                VALUES (?, ?, ?, ?, ?, ?, ?)""")) {
            for (Heir h : heirs) {
                // 포기한 상속인도 행으로 남긴다. 상속분은 0/1로 들어간다
                Fraction f = share.get(h.key());
                ps.setLong(1, caseId);
                ps.setString(2, h.key());
                ps.setString(3, h.relation());
                ps.setString(4, h.renounced() ? "Y" : "N");
                ps.setString(5, h.renounced() ? renounceDoc : null);
                ps.setLong(6, f.num());
                ps.setLong(7, f.den());
                ps.executeUpdate();
            }
            conn.commit();
            System.out.println("상속인 등록 " + share);
        } catch (SQLException e) {
            rollback(conn);
            System.out.println("상속인 등록: 실패 " + firstLine(e));
        }
    }

    /** 지급 방식의 조건에 맞으면 잔액을 줄이고 지급 기록을 넣는다. 맞지 않으면 아무것도 바꾸지 않는다. */
    private static void pay(Connection conn, String label, long caseId, String acct, String heir, String method,
            long amount, String doc) {
        String sql = switch (method) {
            case "간소화" -> PAY_SIMPLE;
            case "법정상속분" -> PAY_SHARE;
            default -> PAY_ALL;
        };
        try (PreparedStatement upd = conn.prepareStatement(sql);
             PreparedStatement rec = conn.prepareStatement(RECORD)) {
            upd.setLong(1, amount);
            upd.setString(2, acct);
            upd.setLong(3, amount);
            upd.setString(4, acct);
            // 방식별로 WHERE 절에 더 붙은 조건의 바인드 값을 채운다
            if (method.equals("간소화")) {
                upd.setLong(5, caseId);
            } else if (method.equals("법정상속분")) {
                upd.setLong(5, amount);
                upd.setLong(6, caseId);
                upd.setString(7, acct);
                upd.setString(8, heir);
            }
            // 조건에 맞지 않으면 한 건도 바뀌지 않는다
            if (upd.executeUpdate() == 0) {
                rollback(conn);
                System.out.println(label + ": 조건에 맞지 않아 거절");
                return;
            }
            rec.setLong(1, caseId);
            rec.setString(2, acct);
            rec.setString(3, heir);
            rec.setString(4, method);
            rec.setLong(5, amount);
            rec.setString(6, doc);
            rec.executeUpdate();
            conn.commit();
            System.out.println(label + ": 처리");
        } catch (SQLException e) {
            rollback(conn);
            System.out.println(label + ": 실패 " + firstLine(e));
        }
    }

    /** 6편의 일반 지급을 시도한다. 사망 거래정지가 걸린 계좌에서는 거절되는지 확인하려고 둔다. */
    private static void withdraw(Connection conn, String label, String acct, long amount) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(WITHDRAW)) {
            ps.setLong(1, amount);
            ps.setString(2, acct);
            ps.setLong(3, amount);
            ps.setString(4, acct);
            System.out.println(label + ": " + (ps.executeUpdate() == 1 ? "처리" : "지급 가능 금액 초과로 거절"));
            conn.commit();
        }
    }

    private static void rollback(Connection conn) {
        try {
            conn.rollback();
        } catch (SQLException ignored) {
            // 연결이 끊긴 경우는 무시한다
        }
    }

    private static String firstLine(SQLException e) {
        return e.getMessage().lines().findFirst().orElse("");
    }

    private static void printBalance(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("""
                SELECT acct_no, owner_key, balance FROM dep_account
                 WHERE acct_no LIKE '110-003-%' ORDER BY acct_no""");
             ResultSet rs = ps.executeQuery()) {
            System.out.println("계좌            예금주        잔액");
            while (rs.next()) {
                System.out.printf("%s %-6s %,11d%n", rs.getString(1), rs.getString(2), rs.getLong(3));
            }
        }
    }
}
