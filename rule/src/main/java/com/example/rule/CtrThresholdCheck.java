package com.example.rule;

import java.sql.Connection;
import java.sql.DriverManager;
import java.time.LocalDate;

/**
 * 같은 현금 거래 금액이 날짜에 따라 보고 대상인지 판정한다.
 *
 * <p>금융 업무 규정 실습 1편 "Java로 기준일의 값 읽기" 절에서 쓴다.
 *
 * <p>현금 합계 1,500만원을 세 날짜의 기준금액과 비교한다. 기준금액은 {@code RegParam} 으로 reg_param 테이블에서 읽는다.
 *
 * <p>실행: {@code ./gradlew -q run}. 먼저 {@code db/01_create_user.sql} 부터 {@code db/03_reg_data.sql} 까지 실행해 둔다.
 *
 * <p>환경 변수: {@code DB_URL}(기본값 {@code jdbc:oracle:thin:@//localhost:1521/FREEPDB1}), {@code DB_USER}(기본값 rulebook), {@code DB_PASSWORD}(기본값은 실습용 비밀번호).
 */
public class CtrThresholdCheck {

    public static void main(String[] args) throws Exception {
        String url = System.getenv().getOrDefault("DB_URL", "jdbc:oracle:thin:@//localhost:1521/FREEPDB1");
        String user = System.getenv().getOrDefault("DB_USER", "rulebook");
        String password = System.getenv().getOrDefault("DB_PASSWORD", "rulebook123");

        long cashTotal = 15_000_000L; // 한 사람이 하루 동안 현금으로 입금한 합계
        // 기준금액이 바뀐 날(2019-07-01)과 그 전날, reg_param에 값이 없는 날짜를 넣었다
        LocalDate[] dates = {
                LocalDate.of(2019, 6, 30),
                LocalDate.of(2019, 7, 1),
                LocalDate.of(2005, 12, 31)
        };

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            RegParam param = new RegParam(conn);
            for (LocalDate date : dates) {
                try {
                    RegParam.Value threshold = param.valueAt("CTR_THRESHOLD", date);
                    // 합계가 기준금액 이상이면 보고 대상이다. 기준금액과 같은 금액도 보고 대상에 들어간다
                    boolean report = cashTotal >= threshold.amount();
                    System.out.printf("%s  기준금액 %,d원(%s)  현금 %,d원  보고 대상: %s%n",
                            date, threshold.amount(), threshold.article(), cashTotal, report ? "예" : "아니요");
                // 그 날짜에 적용할 값이 없으면 판정하지 않고 사유를 출력한다
                } catch (IllegalStateException e) {
                    System.out.println(date + "  " + e.getMessage());
                }
            }
        }
    }
}
