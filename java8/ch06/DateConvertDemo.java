import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.TimeZone;

// java.util.Date 와 java.time 타입을 Instant 를 거쳐 서로 바꾼다.
public class DateConvertDemo {
    public static void main(String[] args) {
        ZoneId seoul = ZoneId.of("Asia/Seoul");
        // 출력이 실행 환경에 따라 달라지지 않도록 기본 시간대를 고정한다.
        TimeZone.setDefault(TimeZone.getTimeZone(seoul));

        // Date 는 시간대가 없는 시각이므로, 시간대를 정해 주어야 날짜가 된다.
        Date date = new Date(1709076600000L);
        Instant instant = date.toInstant();
        LocalDateTime ldt = instant.atZone(seoul).toLocalDateTime();
        LocalDate ld = instant.atZone(seoul).toLocalDate();
        System.out.println("Date → Instant: " + instant);
        System.out.println("Date → LocalDateTime: " + ldt);
        System.out.println("Date → LocalDate: " + ld);
        System.out.println("같은 Date, 뉴욕 날짜: "
                + instant.atZone(ZoneId.of("America/New_York")).toLocalDate());

        Date fromLdt = Date.from(ldt.atZone(seoul).toInstant());
        Date fromLd = Date.from(ld.atStartOfDay(seoul).toInstant());
        System.out.println("LocalDateTime → Date: " + fromLdt.getTime());
        System.out.println("LocalDate → Date: " + fromLd.getTime());

        // Date 는 바꿀 수 있는 객체다.
        Date mutable = new Date(0L);
        mutable.setTime(1000L);
        System.out.println("Date.setTime 뒤: " + mutable.getTime());
    }
}
