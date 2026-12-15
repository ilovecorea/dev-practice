package com.example.deposit.interest;

import static com.example.deposit.interest.InterestCalculator.days;
import static com.example.deposit.interest.InterestCalculator.exact;
import static com.example.deposit.interest.InterestCalculator.interest;

import com.example.deposit.txn.TxnDemo;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import javax.sql.DataSource;

public class InterestDemo {

    public static void main(String[] args) throws Exception {
        System.out.println("[1] 일수 계산");
        printDays(LocalDate.of(2026, 3, 15), LocalDate.of(2026, 3, 16));
        printDays(LocalDate.of(2026, 3, 15), LocalDate.of(2026, 6, 15));
        printDays(LocalDate.of(2026, 1, 1), LocalDate.of(2027, 1, 1));
        printDays(LocalDate.of(2028, 1, 1), LocalDate.of(2029, 1, 1));

        System.out.println();
        System.out.println("[2] 원금 1,000,000원, 연 3.5%, 92일");
        BigDecimal e = exact(1_000_000, new BigDecimal("3.5"), 92);
        System.out.printf("버리기 전 %s원 -> 이자 %,d원%n", e.toPlainString(), interest(1_000_000, new BigDecimal("3.5"), 92));

        System.out.println();
        System.out.println("[3] 원금 100,000,000원, 연 3.5%, 365일: 나누는 순서에 따른 차이");
        BigDecimal daily = new BigDecimal("3.5").divide(BigDecimal.valueOf(36_500), 6, RoundingMode.DOWN);
        BigDecimal early = daily.multiply(BigDecimal.valueOf(100_000_000L)).multiply(BigDecimal.valueOf(365));
        System.out.printf("일이율을 먼저 소수 6자리로 버림: 일이율 %s -> 이자 %,d원%n",
                daily.toPlainString(), InterestCalculator.toWon(early));
        System.out.printf("곱셈을 모두 마친 뒤 나눔:       이자 %,d원%n",
                interest(100_000_000L, new BigDecimal("3.5"), 365));

        System.out.println();
        System.out.println("[4] 원금 1,000,000원, 연 3%, 2028년 1년(366일)");
        System.out.printf("이자 %,d원%n", interest(1_000_000, new BigDecimal("3"), 366));

        DataSource ds = TxnDemo.dataSource();
        RateRepository repo = new RateRepository(ds);

        System.out.println();
        System.out.println("[5] 정기예금(201) 12개월 가입일별 기본이율");
        for (LocalDate d : List.of(LocalDate.of(2026, 3, 15), LocalDate.of(2026, 6, 30), LocalDate.of(2026, 7, 1))) {
            System.out.printf("가입일 %s -> 연 %s%%%n", d, repo.rateOn("201", 'B', 12, d).toPlainString());
        }

        System.out.println();
        System.out.println("[6] 보통예금(101) 10,000,000원, 2026-03-15 ~ 2026-09-20 전날");
        List<RateSegment> segs = repo.segments("101", 'B', 0,
                LocalDate.of(2026, 3, 15), LocalDate.of(2026, 9, 20));
        long perSegment = 0;
        for (RateSegment s : segs) {
            BigDecimal x = exact(10_000_000, s.ratePercent(), s.days());
            long won = InterestCalculator.toWon(x);
            perSegment += won;
            System.out.printf("%s ~ %s 전날 %3d일 연 %s%% -> %s원%n",
                    s.from(), s.to(), s.days(), s.ratePercent().toPlainString(), x.toPlainString());
        }
        System.out.printf("구간마다 원 미만을 버린 뒤 더함: %,d원%n", perSegment);
        System.out.printf("구간 이자를 더한 뒤 한 번 버림: %,d원%n", interest(10_000_000, segs));
    }

    private static void printDays(LocalDate from, LocalDate to) {
        System.out.printf("%s ~ %s 전날: %d일%n", from, to, days(from, to));
    }
}
