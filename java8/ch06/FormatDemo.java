import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// DateTimeFormatter 로 날짜를 문자열로 바꾸고, 틀리기 쉬운 패턴 문자를 확인한다.
public class FormatDemo {

    // DateTimeFormatter 는 불변이라 상수로 두고 여러 스레드가 함께 써도 된다.
    static final DateTimeFormatter BASIC = DateTimeFormatter.ofPattern("yyyyMMdd");
    static final DateTimeFormatter DATE_TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) {
        LocalDateTime dateTime = LocalDateTime.of(2024, 12, 30, 9, 5, 7);

        System.out.println("yyyyMMdd: " + dateTime.format(BASIC));
        System.out.println("yyyy-MM-dd HH:mm:ss: " + dateTime.format(DATE_TIME));
        System.out.println("ISO_LOCAL_DATE: "
                + dateTime.format(DateTimeFormatter.ISO_LOCAL_DATE));
        System.out.println("toString: " + dateTime);

        // 대소문자를 잘못 써도 오류 없이 다른 값이 출력된다.
        System.out.println("YYYY-MM-dd: "
                + dateTime.format(DateTimeFormatter.ofPattern("YYYY-MM-dd")));
        System.out.println("yyyy-mm-dd: "
                + dateTime.format(DateTimeFormatter.ofPattern("yyyy-mm-dd")));
        System.out.println("DD (2월 1일): " + LocalDateTime.of(2024, 2, 1, 0, 0)
                .format(DateTimeFormatter.ofPattern("DD")));
        System.out.println("hh:mm (16시 30분): "
                + LocalDateTime.of(2024, 12, 30, 16, 30)
                        .format(DateTimeFormatter.ofPattern("hh:mm")));
    }
}
