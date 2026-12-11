// 중급 4편 "미국 시간 형식의 공백 변경" 절. Java 21부터 PM 앞 공백이 U+202F 다.
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.FormatStyle;
import java.util.Locale;

public class UsTime {
    public static void main(String[] args) {
        LocalDateTime dt = LocalDateTime.of(2026, 12, 25, 15, 30);
        String us = dt.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(Locale.US));
        System.out.println(us + " | " + String.format("U+%04X", (int) us.charAt(us.length() - 3)));

        DateTimeFormatter usTime = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(Locale.US);
        try {
            System.out.println(LocalTime.parse("3:30 PM", usTime));
        } catch (DateTimeParseException e) {
            System.out.println(e.getMessage());
        }
        DateTimeFormatter fixed = DateTimeFormatter.ofPattern("h:mm a", Locale.US);
        System.out.println(LocalTime.of(15, 30).format(fixed) + " | " + LocalTime.parse("3:30 PM", fixed));
    }
}
