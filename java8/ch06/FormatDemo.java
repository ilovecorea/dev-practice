import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

// DateTimeFormatter 로 날짜를 문자열로 바꾸고, 문자열을 날짜로 읽는다.
public class FormatDemo {

    // DateTimeFormatter 는 불변이라 상수로 두고 여러 스레드가 함께 써도 된다.
    static final DateTimeFormatter BASIC = DateTimeFormatter.ofPattern("yyyyMMdd");
    static final DateTimeFormatter DASH = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    static final DateTimeFormatter STRICT = DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    public static void main(String[] args) {
        LocalDateTime dateTime = LocalDateTime.of(2024, 12, 30, 9, 5, 7);

        System.out.println("yyyyMMdd            : " + dateTime.format(BASIC));
        System.out.println("yyyy-MM-dd HH:mm:ss : " + dateTime.format(DATE_TIME));
        System.out.println("ISO_LOCAL_DATE      : " + dateTime.format(DateTimeFormatter.ISO_LOCAL_DATE));
        System.out.println("toString            : " + dateTime);

        // 대문자 YYYY 는 주 기준 연도라서 연말에 다음 해가 나온다.
        System.out.println("YYYY-MM-dd          : " + dateTime.format(DateTimeFormatter.ofPattern("YYYY-MM-dd")));
        // 소문자 hh 는 12시간제, mm 은 분, MM 은 월이다.
        System.out.println("hh:mm (16시 30분)   : " + LocalDateTime.of(2024, 12, 30, 16, 30).format(DateTimeFormatter.ofPattern("hh:mm")));

        System.out.println("parse yyyyMMdd      : " + LocalDate.parse("20240228", BASIC));
        System.out.println("parse ISO           : " + LocalDate.parse("2024-02-28"));

        // 없는 날짜: 기본 설정(SMART)은 그 달의 마지막 날로 바꾸고, STRICT 는 예외를 던진다.
        System.out.println("2023-02-30 (기본)   : " + LocalDate.parse("2023-02-30", DASH));
        try {
            LocalDate.parse("2023-02-30", STRICT);
        } catch (DateTimeParseException e) {
            System.out.println("2023-02-30 (STRICT) : " + e.getMessage());
        }
        // STRICT 에서 연도를 yyyy 로 적으면 있는 날짜도 읽지 못한다.
        try {
            LocalDate.parse("2023-02-28", DateTimeFormatter.ofPattern("yyyy-MM-dd").withResolverStyle(ResolverStyle.STRICT));
        } catch (DateTimeParseException e) {
            // 메시지 뒤쪽의 필드 목록은 실행할 때마다 순서가 달라서 앞부분만 출력한다.
            String message = e.getMessage();
            System.out.println("yyyy + STRICT       : " + message.substring(0, message.indexOf('{')).trim());
        }
        try {
            LocalDate.parse("2023-02-32", DASH);
        } catch (DateTimeParseException e) {
            System.out.println("2023-02-32 (기본)   : " + e.getMessage());
        }
        try {
            LocalDate.parse("2024/02/28", DASH);
        } catch (DateTimeParseException e) {
            System.out.println("형식 다름           : " + e.getMessage());
        }
    }
}
