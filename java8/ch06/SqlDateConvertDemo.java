import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.TimeZone;

// java.sql.Date, Timestamp 는 전용 변환 메서드로 java.time 타입과 바꾼다.
public class SqlDateConvertDemo {
    public static void main(String[] args) {
        // 변환 메서드는 JVM 의 기본 시간대를 쓰므로 고정한다.
        TimeZone.setDefault(TimeZone.getTimeZone(ZoneId.of("Asia/Seoul")));

        java.sql.Date sqlDate = java.sql.Date.valueOf(LocalDate.of(2024, 2, 28));
        Timestamp ts = Timestamp.valueOf(LocalDateTime.of(2024, 2, 28, 16, 30));
        System.out.println("sql.Date → LocalDate: " + sqlDate.toLocalDate());
        System.out.println("Timestamp → LDT: " + ts.toLocalDateTime());

        // java.sql.Date 는 java.util.Date 의 하위 클래스지만
        // toInstant 를 지원하지 않는다.
        java.util.Date asUtilDate = sqlDate;
        try {
            asUtilDate.toInstant();
        } catch (UnsupportedOperationException e) {
            System.out.println("sql.Date.toInstant(): "
                    + "UnsupportedOperationException");
        }
    }
}
