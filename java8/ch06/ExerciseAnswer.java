import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

// 연습 문제의 풀이
public class ExerciseAnswer {

    static final Map<String, String> OWNERS = new HashMap<>();
    static {
        OWNERS.put("110-001", "kim");
    }

    static final DateTimeFormatter STRICT = DateTimeFormatter
            .ofPattern("uuuu-MM-dd")
            .withResolverStyle(ResolverStyle.STRICT);

    // 4. STRICT 로 읽어 보고, 예외가 나면 없는 날짜로 판단한다.
    static boolean isValidDate(String text) {
        try {
            LocalDate.parse(text, STRICT);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public static void main(String[] args) {
        // 1. 예금주 이름의 길이. 계좌가 없으면 0
        int len1 = Optional.ofNullable(OWNERS.get("110-001"))
                .map(String::length)
                .orElse(0);
        int len2 = Optional.ofNullable(OWNERS.get("999-999"))
                .map(String::length)
                .orElse(0);
        System.out.println("1. " + len1 + " " + len2);

        // 2. 2024-01-31 에 시작한 적금의 1~3회차 납입일
        LocalDate start = LocalDate.of(2024, 1, 31);
        StringBuilder dates = new StringBuilder();
        for (int n = 1; n <= 3; n++) {
            dates.append(n == 1 ? "" : " ").append(start.plusMonths(n));
        }
        System.out.println("2. " + dates);

        // 3. 2024-03-01 부터 2024-12-31 까지 종료일을 포함한 일수
        long days = ChronoUnit.DAYS.between(LocalDate.of(2024, 3, 1),
                LocalDate.of(2024, 12, 31)) + 1;
        System.out.println("3. " + days);

        // 4. 있는 날짜인지 검사
        System.out.println("4. " + isValidDate("2024-02-29") + " "
                + isValidDate("2023-02-29"));

        // 5. 같은 Date 의 서울 날짜와 UTC 날짜
        Date date = new Date(1709222400000L);
        System.out.println("5. "
                + date.toInstant().atZone(ZoneId.of("Asia/Seoul")).toLocalDate()
                + " " + date.toInstant().atZone(ZoneId.of("UTC")).toLocalDate());
    }
}
