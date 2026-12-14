import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.TimeZone;

// java.util.Date, Calendar, java.sql 타입과 java.time 타입을 서로 바꾼다.
public class LegacyConvertDemo {
    public static void main(String[] args) {
        ZoneId seoul = ZoneId.of("Asia/Seoul");
        // 출력이 실행 환경에 따라 달라지지 않도록 기본 시간대를 고정한다.
        TimeZone.setDefault(TimeZone.getTimeZone(seoul));

        // 1. Date → java.time: Date 는 시간대가 없는 시각이므로, 시간대를 정해 주어야 날짜가 된다.
        Date date = new Date(1709076600000L);
        Instant instant = date.toInstant();
        LocalDateTime ldt = instant.atZone(seoul).toLocalDateTime();
        LocalDate ld = instant.atZone(seoul).toLocalDate();
        System.out.println("Date → Instant        : " + instant);
        System.out.println("Date → LocalDateTime  : " + ldt);
        System.out.println("Date → LocalDate      : " + ld);
        System.out.println("같은 Date, 뉴욕 날짜  : " + instant.atZone(ZoneId.of("America/New_York")).toLocalDate());

        // 2. java.time → Date
        Date fromLdt = Date.from(ldt.atZone(seoul).toInstant());
        Date fromLd = Date.from(ld.atStartOfDay(seoul).toInstant());
        System.out.println("LocalDateTime → Date  : " + fromLdt.getTime());
        System.out.println("LocalDate → Date      : " + fromLd.getTime());

        // 3. Calendar ↔ java.time
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2024, Calendar.FEBRUARY, 28, 16, 30, 0);
        System.out.println("Calendar 의 월        : " + cal.get(Calendar.MONTH) + " (0부터 시작)");
        System.out.println("Calendar → LocalDate  : " + cal.toInstant().atZone(seoul).toLocalDate());
        GregorianCalendar gc = GregorianCalendar.from(ldt.atZone(seoul));
        System.out.println("java.time → Calendar  : " + gc.get(Calendar.YEAR) + "-" + (gc.get(Calendar.MONTH) + 1) + "-" + gc.get(Calendar.DAY_OF_MONTH));

        // 4. java.sql 타입: 전용 변환 메서드를 쓴다.
        java.sql.Date sqlDate = java.sql.Date.valueOf(LocalDate.of(2024, 2, 28));
        Timestamp ts = Timestamp.valueOf(LocalDateTime.of(2024, 2, 28, 16, 30));
        System.out.println("sql.Date → LocalDate  : " + sqlDate.toLocalDate());
        System.out.println("Timestamp → LDT       : " + ts.toLocalDateTime());
        try {
            sqlDate.toInstant();
        } catch (UnsupportedOperationException e) {
            System.out.println("sql.Date.toInstant()  : UnsupportedOperationException");
        }

        // 5. Date 는 바꿀 수 있는 객체다.
        Date mutable = new Date(0L);
        mutable.setTime(1000L);
        System.out.println("Date.setTime 뒤       : " + mutable.getTime());
    }
}
