import com.example.fw.DateUtil;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;

/** DateUtil.daysBetween 과 java.time 의 일수 계산 결과를 같은 입력으로 비교한다. */
public class DateCompare {
    static final DateTimeFormatter YMD =
            DateTimeFormatter.ofPattern("uuuuMMdd").withResolverStyle(ResolverStyle.STRICT);

    public static void main(String[] args) {
        String[][] cases = {
            {"20260101", "20270101"}, {"20240101", "20250101"}, {"20260101", "20270230"},
            {"20260101", "20271332"}, {"20260101", "2027-01-01"}, {"19870501", "19870601"}};
        System.out.println("FROM\tTO\tDATEUTIL\tJAVA_TIME");
        for (String[] c : cases) {
            System.out.println(c[0] + "\t" + c[1] + "\t" + legacy(c[0], c[1]) + "\t" + javaTime(c[0], c[1]));
        }
    }

    static String legacy(String from, String to) {
        try { return String.valueOf(DateUtil.daysBetween(from, to)); }
        catch (Exception e) { return e.getClass().getSimpleName(); }
    }

    static String javaTime(String from, String to) {
        try { return String.valueOf(ChronoUnit.DAYS.between(LocalDate.parse(from, YMD), LocalDate.parse(to, YMD))); }
        catch (Exception e) { return e.getClass().getSimpleName(); }
    }
}
