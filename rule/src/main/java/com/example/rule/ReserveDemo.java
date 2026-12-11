package com.example.rule;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;

/**
 * 지급준비자산 예치 실적을 저장하고, 감독규정 제24조의 기준을 지켰는지 판정한다.
 *
 * <p>금융 업무 규정 실습 9편 "Java로 지급준비자산 예치 판정하기" 절에서 쓴다.
 *
 * <p>필요 금액과 예치 기한은 v_reserve_check 뷰에서 읽는다. 판정 기준은 합계, 중앙회 예탁금, 예치 기한 세 가지다.
 *
 * <p>실행: {@code ./gradlew -q reserve}. 먼저 {@code db/36_savings_bank.sql}, {@code db/37_savings_bank_data.sql} 을 실행해 둔다.
 *
 * <p>환경 변수: {@code DB_URL}(기본값 {@code jdbc:oracle:thin:@//localhost:1521/FREEPDB1}), {@code DB_USER}(기본값 rulebook), {@code DB_PASSWORD}(기본값은 실습용 비밀번호).
 */
public class ReserveDemo {

    // 같은 기준월, 같은 자산 종류의 행이 있으면 금액과 예치일을 고치고, 없으면 새로 넣는다
    private static final String SAVE = """
            MERGE INTO sb_reserve_holding h
            USING (SELECT TO_DATE(?, 'YYYY-MM-DD') AS base_month, ? AS asset_kind, ? AS amount,
                          TO_DATE(?, 'YYYY-MM-DD') AS deposited_on FROM dual) s
               ON (h.base_month = s.base_month AND h.asset_kind = s.asset_kind)
             WHEN MATCHED THEN UPDATE SET h.amount = s.amount, h.deposited_on = s.deposited_on
             WHEN NOT MATCHED THEN INSERT (base_month, asset_kind, amount, deposited_on)
                  VALUES (s.base_month, s.asset_kind, s.amount, s.deposited_on)
            """;

    // 필요 합계, 중앙회 예탁금 필요 금액, 예치 합계, 중앙회 예탁금, 마지막 예치일, 예치 기한을 읽는다
    private static final String CHECK = """
            SELECT req_total, req_central, held_total, held_central, last_deposited, deposit_due
              FROM v_reserve_check WHERE base_month = TO_DATE(?, 'YYYY-MM-DD')
            """;

    public static void main(String[] args) throws Exception {
        String url = System.getenv().getOrDefault("DB_URL", "jdbc:oracle:thin:@//localhost:1521/FREEPDB1");
        String user = System.getenv().getOrDefault("DB_USER", "rulebook");
        String password = System.getenv().getOrDefault("DB_PASSWORD", "rulebook123");
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            conn.setAutoCommit(false);
            // 1. 12월 9일: 합계는 충분하지만 중앙회 예탁금이 80%에 못 미친다
            deposit(conn, "2026-11-01", 1_900_000_000L, 700_000_000L, "2026-12-09");
            // 2. 12월 10일: 유가증권 일부를 중앙회 예탁금으로 옮긴다
            deposit(conn, "2026-11-01", 2_100_000_000L, 500_000_000L, "2026-12-10");
        }
    }

    /** 기준월(그달 1일로 적는다)의 예치 실적을 저장하고 판정 결과를 출력한다. */
    static void deposit(Connection conn, String month, long central, long securities, String on) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement(SAVE)) {
            for (Object[] row : new Object[][] {{"중앙회예탁금", central}, {"유가증권", securities}}) {
                ps.setString(1, month);
                ps.setString(2, (String) row[0]);
                ps.setLong(3, (Long) row[1]);
                ps.setString(4, on);
                ps.executeUpdate();
            }
        }
        conn.commit();
        try (PreparedStatement ps = conn.prepareStatement(CHECK)) {
            ps.setString(1, month);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                System.out.printf("%s 예치 중앙회 %,d 유가증권 %,d: %s%n", on, central, securities,
                        judge(rs.getLong(1), rs.getLong(2), rs.getLong(3), rs.getLong(4),
                              rs.getDate(5).toLocalDate(), rs.getDate(6).toLocalDate()));
            }
        }
    }

    // 세 기준을 따로 판정해 어긴 것을 모두 알린다
    static String judge(long reqTotal, long reqCentral, long heldTotal, long heldCentral,
                        LocalDate deposited, LocalDate due) {
        StringBuilder sb = new StringBuilder();
        // 지급준비자산 합계가 필요 합계 이상이어야 한다
        if (heldTotal < reqTotal) {
            sb.append(String.format("합계 %,d원 부족 ", reqTotal - heldTotal));
        }
        // 중앙회 예탁금이 필요 합계의 80%(sb_reserve_rate의 CENTRAL_SHARE) 이상이어야 한다
        if (heldCentral < reqCentral) {
            sb.append(String.format("중앙회 예탁금 %,d원 부족 ", reqCentral - heldCentral));
        }
        // 마지막 예치일이 예치 기한(다음 달 10일)을 넘지 않아야 한다
        if (deposited.isAfter(due)) {
            sb.append("예치 기한(" + due + ") 초과 ");
        }
        return sb.isEmpty() ? "기준 충족" : sb.toString().trim();
    }
}
