package com.example.deposit;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Random;

/**
 * 업무 규칙에 맞는 고객과 계좌를 만든다.
 * 같은 seed 를 넣으면 언제나 같은 데이터가 만들어진다.
 */
final class TestDataGenerator {

    /** 지점 코드와, 나이와 개설일을 계산하는 기준일. 기준일을 고정해야 실행한 날과 상관없이 같은 데이터가 나온다. */
    private static final String[] BRANCHES = {"101", "205", "310"};
    private static final LocalDate BASE_DATE = LocalDate.of(2026, 12, 9);

    private final Random random;

    TestDataGenerator(long seed) {
        this.random = new Random(seed);
    }

    /** 고객을 customers 명 만들고 고객마다 계좌를 하나 또는 둘 만든다. 1,000명마다 묶어서 DB에 보낸다. */
    void generate(Connection conn, int customers) throws SQLException {
        conn.setAutoCommit(false);
        try (PreparedStatement pc = conn.prepareStatement("INSERT INTO customer VALUES (?, ?, ?, ?, ?)");
             PreparedStatement pa = conn.prepareStatement("INSERT INTO account VALUES (?, ?, ?, ?, ?)")) {
            int seq = 0;
            for (int id = 1; id <= customers; id++) {
                String branch = BRANCHES[random.nextInt(BRANCHES.length)];
                // 만 19세부터 80세까지
                LocalDate birth = BASE_DATE.minusYears(19 + random.nextInt(62)).minusDays(random.nextInt(365));
                pc.setLong(1, id);
                pc.setString(2, "고객" + String.format("%06d", id));
                pc.setDate(3, Date.valueOf(birth));
                pc.setString(4, String.format("010-%04d-%04d", id % 10000, random.nextInt(10000)));
                pc.setString(5, branch);
                pc.addBatch();

                // 모든 고객은 입출금이 자유로운 예금 하나를 갖고, 일부는 정기예금이나 적금을 더 갖는다.
                seq = addAccount(pa, ++seq, id, branch, "DDA");
                // 25%는 정기예금(TDA), 10%는 적금(ISA)을 하나 더 갖는다.
                int r = random.nextInt(100);
                if (r < 25) {
                    seq = addAccount(pa, ++seq, id, branch, "TDA");
                } else if (r < 35) {
                    seq = addAccount(pa, ++seq, id, branch, "ISA");
                }
                if (id % 1000 == 0) {
                    pc.executeBatch();
                    pa.executeBatch();
                }
            }
            pc.executeBatch();
            pa.executeBatch();
        }
        conn.commit();
    }

    /** 계좌 한 건을 배치에 더한다. 계좌번호는 지점-과목-일련번호 6자리다. */
    private int addAccount(PreparedStatement pa, int seq, long custId, String branch, String product)
            throws SQLException {
        String subject = switch (product) {
            case "DDA" -> "01";
            case "TDA" -> "02";
            default -> "03";
        };
        pa.setString(1, branch + "-" + subject + "-" + String.format("%06d", seq));
        pa.setLong(2, custId);
        pa.setString(3, product);
        pa.setDate(4, Date.valueOf(openDate()));
        pa.setLong(5, balance(product));
        pa.addBatch();
        return seq;
    }

    /** 최근 10년 안의 평일. 토요일과 일요일에는 계좌를 개설하지 않는다. */
    private LocalDate openDate() {
        LocalDate d = BASE_DATE.minusDays(1 + random.nextInt(3650));
        while (d.getDayOfWeek() == DayOfWeek.SATURDAY || d.getDayOfWeek() == DayOfWeek.SUNDAY) {
            d = d.minusDays(1);
        }
        return d;
    }

    /** 상품의 업무 규칙에 맞는 잔액을 만든다. */
    private long balance(String product) {
        return switch (product) {
            // 정기예금: 100만 원 단위, 100만 원부터 5,000만 원까지
            case "TDA" -> (1 + random.nextInt(50)) * 1_000_000L;
            // 적금: 월 10만 원 단위 납입을 1~24회 한 잔액
            case "ISA" -> (1 + random.nextInt(10)) * 100_000L * (1 + random.nextInt(24));
            // 입출금이 자유로운 예금: 10%는 잔액 0원, 나머지는 1원부터 1,000만 원 미만
            default -> random.nextInt(10) == 0 ? 0 : 1 + random.nextInt(9_999_999);
        };
    }
}
