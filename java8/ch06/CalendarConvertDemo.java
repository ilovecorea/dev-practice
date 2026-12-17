import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

// Calendar 와 java.time 타입을 서로 바꾸고, 월 번호의 차이를 확인한다.
public class CalendarConvertDemo {
    public static void main(String[] args) {
        ZoneId seoul = ZoneId.of("Asia/Seoul");
        TimeZone.setDefault(TimeZone.getTimeZone(seoul));

        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2024, Calendar.FEBRUARY, 28, 16, 30, 0);
        System.out.println("Calendar 의 월: "
                + cal.get(Calendar.MONTH) + " (0부터 시작)");
        System.out.println("Calendar → LocalDate: "
                + cal.toInstant().atZone(seoul).toLocalDate());

        GregorianCalendar gc = GregorianCalendar.from(
                LocalDateTime.of(2024, 2, 28, 8, 30).atZone(seoul));
        System.out.println("java.time → Calendar: " + gc.get(Calendar.YEAR)
                + "-" + (gc.get(Calendar.MONTH) + 1)
                + "-" + gc.get(Calendar.DAY_OF_MONTH));
    }
}
