import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

// 문자열을 날짜로 읽고, 없는 날짜와 형식이 다른 문자열의 처리를 확인한다.
public class ParseDemo {

    static final DateTimeFormatter BASIC = DateTimeFormatter.ofPattern("yyyyMMdd");
    static final DateTimeFormatter DASH = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    static final DateTimeFormatter STRICT = DateTimeFormatter
            .ofPattern("uuuu-MM-dd")
            .withResolverStyle(ResolverStyle.STRICT);

    public static void main(String[] args) {
        System.out.println("parse yyyyMMdd: " + LocalDate.parse("20240228", BASIC));
        System.out.println("parse ISO: " + LocalDate.parse("2024-02-28"));

        // 없는 날짜: 기본 설정(SMART)은 그 달의 마지막 날로 바꾸고,
        // STRICT 는 예외를 던진다.
        System.out.println("2023-02-30 (기본): "
                + LocalDate.parse("2023-02-30", DASH));
        try {
            LocalDate.parse("2023-02-30", STRICT);
        } catch (DateTimeParseException e) {
            System.out.println("2023-02-30 (STRICT): " + e.getMessage());
        }
        // STRICT 에서 연도를 yyyy 로 적으면 있는 날짜도 읽지 못한다.
        try {
            LocalDate.parse("2023-02-28", DateTimeFormatter.ofPattern("yyyy-MM-dd")
                    .withResolverStyle(ResolverStyle.STRICT));
        } catch (DateTimeParseException e) {
            // 메시지 뒤쪽의 필드 목록은 실행할 때마다 순서가 달라서
            // 앞부분만 출력한다.
            String message = e.getMessage();
            System.out.println("yyyy + STRICT: "
                    + message.substring(0, message.indexOf('{')).trim());
        }
        try {
            LocalDate.parse("2023-02-32", DASH);
        } catch (DateTimeParseException e) {
            System.out.println("2023-02-32 (기본): " + e.getMessage());
        }
        try {
            LocalDate.parse("2024/02/28", DASH);
        } catch (DateTimeParseException e) {
            System.out.println("형식 다름: " + e.getMessage());
        }
    }
}
