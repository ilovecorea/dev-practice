package com.example.deposit.interest;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

/** 상품별 이율 이력을 읽는다. */
public class RateRepository {

    private static final String RATE_ON = """
            SELECT rate
              FROM product_rate
             WHERE product_code = ? AND rate_kind = ? AND term_month = ?
               AND apply_from <= ?
             ORDER BY apply_from DESC
             FETCH FIRST 1 ROW ONLY""";

    private static final String SEGMENTS = """
            SELECT seg_from, seg_to, rate
              FROM (SELECT GREATEST(apply_from, ?) AS seg_from,
                           LEAST(NVL(LEAD(apply_from) OVER (ORDER BY apply_from), ?), ?) AS seg_to,
                           rate
                      FROM product_rate
                     WHERE product_code = ? AND rate_kind = ? AND term_month = ?)
             WHERE seg_from < seg_to
             ORDER BY seg_from""";

    private final DataSource ds;

    public RateRepository(DataSource ds) {
        this.ds = ds;
    }

    /** 기준일에 적용하는 이율. 거치식과 적립식은 가입일을 기준일로 넘긴다. */
    public BigDecimal rateOn(String product, char kind, int termMonth, LocalDate date) throws SQLException {
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(RATE_ON)) {
            ps.setString(1, product);
            ps.setString(2, String.valueOf(kind));
            ps.setInt(3, termMonth);
            ps.setDate(4, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalStateException("이율이 없습니다: " + product + " " + kind + " " + termMonth + " " + date);
                }
                return rs.getBigDecimal(1);
            }
        }
    }

    /** from부터 to 전날까지를 이율이 바뀐 날로 나눈 구간. 입출금이 자유로운 예금에 쓴다. */
    public List<RateSegment> segments(String product, char kind, int termMonth, LocalDate from, LocalDate to)
            throws SQLException {
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(SEGMENTS)) {
            ps.setDate(1, Date.valueOf(from));
            ps.setDate(2, Date.valueOf(to));
            ps.setDate(3, Date.valueOf(to));
            ps.setString(4, product);
            ps.setString(5, String.valueOf(kind));
            ps.setInt(6, termMonth);
            List<RateSegment> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new RateSegment(rs.getDate(1).toLocalDate(), rs.getDate(2).toLocalDate(),
                            rs.getBigDecimal(3)));
                }
            }
            if (list.isEmpty() || !list.getFirst().from().equals(from)) {
                throw new IllegalStateException("시작일에 적용할 이율이 없습니다: " + product + " " + from);
            }
            return list;
        }
    }
}
