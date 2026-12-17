import java.time.LocalDate;

// 월말 날짜에 개월을 더하면 그 달의 마지막 날로 맞춰진다.
public class PlusMonthsDemo {
    public static void main(String[] args) {
        LocalDate jan31 = LocalDate.of(2024, 1, 31);
        System.out.println("1/31 + 1개월: " + jan31.plusMonths(1));
        System.out.println("2023-01-31 + 1개월: "
                + LocalDate.of(2023, 1, 31).plusMonths(1));

        // 1개월을 두 번 더한 결과와 2개월을 한 번 더한 결과가 다르다.
        System.out.println("1/31 + 1개월 + 1개월: "
                + jan31.plusMonths(1).plusMonths(1));
        System.out.println("1/31 + 2개월: " + jan31.plusMonths(2));

        // 매월 돌아오는 날짜는 시작일에 plusMonths(n) 을 호출해 구한다.
        for (int n = 1; n <= 4; n++) {
            System.out.println(n + "회차: " + jan31.plusMonths(n));
        }
    }
}
