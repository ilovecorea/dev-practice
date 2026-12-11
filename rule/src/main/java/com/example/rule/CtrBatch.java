package com.example.rule;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * 1거래일의 현금 거래를 합산해 고액현금거래 보고 대상을 ctr_report에 기록한다.
 *
 * <p>금융 업무 규정 실습 4편 "Java로 보고 대상 기록하기" 절에서 쓴다.
 *
 * <p>기준금액은 거래일에 시행 중인 값을 reg_param에서, 보고 기한 일수는 aml_policy에서 읽는다. 같은 거래일을 여러 번 실행해도 보고는 한 번만 기록한다.
 *
 * <p>실행: {@code ./gradlew -q ctr}(거래일 2026-12-08). 다른 거래일은 {@code ./gradlew -q ctr -PtxDate=2026-12-04} 처럼 넘긴다. 먼저 1편의 {@code db/02_reg_tables.sql}, {@code db/03_reg_data.sql} 과 4편의 {@code db/12_ctr.sql}, {@code db/13_ctr_data.sql} 을 실행해 둔다.
 *
 * <p>환경 변수: {@code DB_URL}(기본값 {@code jdbc:oracle:thin:@//localhost:1521/FREEPDB1}), {@code DB_USER}(기본값 rulebook), {@code DB_PASSWORD}(기본값은 실습용 비밀번호).
 */
public class CtrBatch {

    // 같은 거래자의 현금 거래를 지급과 영수로 나눠 합산한다. 합산 제외 거래(exclude_code)는 뺀다.
    // 지급 합계와 영수 합계를 각각 기준금액과 비교한다. 둘을 더해서 비교하지 않는다.
    private static final String DAILY_SUM = """
            SELECT party_key, direction, SUM(amount) AS total
              FROM cash_tx
             WHERE tx_date = ? AND exclude_code IS NULL
             GROUP BY party_key, direction
            HAVING SUM(amount) >= ?
             ORDER BY party_key, direction
            """;

    // 같은 거래일을 다시 실행해도 이미 기록한 보고는 건너뛴다.
    private static final String INSERT_REPORT = """
            INSERT INTO ctr_report (party_key, tx_date, direction, total, threshold, due_date)
            SELECT ?, ?, ?, ?, ?, ? FROM dual
             WHERE NOT EXISTS (SELECT 1 FROM ctr_report
                                WHERE party_key = ? AND tx_date = ? AND direction = ?)
            """;

    public static void main(String[] args) throws Exception {
        String url = System.getenv().getOrDefault("DB_URL", "jdbc:oracle:thin:@//localhost:1521/FREEPDB1");
        String user = System.getenv().getOrDefault("DB_USER", "rulebook");
        String password = System.getenv().getOrDefault("DB_PASSWORD", "rulebook123");
        LocalDate txDate = args.length > 0 ? LocalDate.parse(args[0]) : LocalDate.of(2026, 12, 8);

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            conn.setAutoCommit(false);
            // 기준금액은 실행한 날이 아니라 거래일에 시행 중이던 값을 쓴다
            RegParam.Value threshold = new RegParam(conn).valueAt("CTR_THRESHOLD", txDate);
            LocalDate due = dueDate(txDate, policy(conn, "CTR_DUE_DAYS"));
            System.out.printf("거래일 %s, 기준금액 %,d원(%s), 보고 기한 %s%n",
                    txDate, threshold.amount(), threshold.article(), due);

            int count = 0;
            try (PreparedStatement sum = conn.prepareStatement(DAILY_SUM);
                 PreparedStatement insert = conn.prepareStatement(INSERT_REPORT)) {
                sum.setDate(1, Date.valueOf(txDate));
                sum.setLong(2, threshold.amount());
                try (ResultSet rs = sum.executeQuery()) {
                    while (rs.next()) {
                        insert.setString(1, rs.getString("party_key"));
                        insert.setDate(2, Date.valueOf(txDate));
                        insert.setString(3, rs.getString("direction"));
                        insert.setLong(4, rs.getLong("total"));
                        insert.setLong(5, threshold.amount());
                        insert.setDate(6, Date.valueOf(due));
                        insert.setString(7, rs.getString("party_key"));
                        insert.setDate(8, Date.valueOf(txDate));
                        insert.setString(9, rs.getString("direction"));
                        // 이미 기록한 보고이면 0건이 들어간다
                        int added = insert.executeUpdate();
                        count += added;
                        System.out.printf("  %s %s %,d원 -> %s%n",
                                rs.getString("party_key"), rs.getString("direction"), rs.getLong("total"),
                                added == 1 ? "보고 대상" : "이미 기록함");
                    }
                }
            }
            conn.commit();
            System.out.println("새로 기록한 보고 대상 " + count + "건");
        }
    }

    /** 거래일 다음 날부터 days일째 되는 날. 토요일이나 일요일이면 다음 월요일로 미룬다(공휴일은 영업일 달력으로 따로 확인). */
    static LocalDate dueDate(LocalDate txDate, int days) {
        // 기간의 첫날(거래일)은 세지 않으므로, 거래일에 days를 더한 날이 days일째다
        LocalDate due = txDate.plusDays(days);
        while (due.getDayOfWeek() == DayOfWeek.SATURDAY || due.getDayOfWeek() == DayOfWeek.SUNDAY) {
            due = due.plusDays(1);
        }
        return due;
    }

    /** aml_policy에서 내부 기준 값을 읽는다. */
    static int policy(Connection conn, String code) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement("SELECT policy_value FROM aml_policy WHERE policy_code = ?")) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalStateException(code + ": aml_policy에 값이 없습니다");
                }
                return rs.getInt(1);
            }
        }
    }
}
