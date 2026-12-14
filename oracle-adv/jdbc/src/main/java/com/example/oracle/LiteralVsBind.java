package com.example.oracle;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

/** 계좌 1,000개의 잔액을 리터럴 SQL과 바인드 변수로 각각 조회해, 걸린 시간과 하드 파스 횟수를 비교한다. */
public class LiteralVsBind {
    public static void main(String[] args) throws Exception {
        try (Connection c = Db.connect()) {
            // 리터럴 SQL: 계좌 번호를 SQL 문자열에 이어 붙인다. 계좌마다 SQL 문장이 다르다.
            long hard0 = Db.stat(c, "parse count (hard)");
            long t0 = System.nanoTime();
            long sum = 0;
            try (Statement st = c.createStatement()) {
                for (int i = 1; i <= 1000; i++) {
                    String acct = String.format("110-%06d", i);
                    try (ResultSet rs = st.executeQuery(
                            "select /* literal */ balance from account where account_no = '" + acct + "'")) {
                        rs.next();
                        sum += rs.getLong(1);
                    }
                }
            }
            print("literal", t0, Db.stat(c, "parse count (hard)") - hard0, sum);

            // 바인드 변수: SQL 문장은 하나이고, 계좌 번호만 ? 자리에 넘긴다.
            hard0 = Db.stat(c, "parse count (hard)");
            t0 = System.nanoTime();
            sum = 0;
            try (PreparedStatement ps = c.prepareStatement(
                    "select /* bind */ balance from account where account_no = ?")) {
                for (int i = 1; i <= 1000; i++) {
                    ps.setString(1, String.format("110-%06d", i));
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        sum += rs.getLong(1);
                    }
                }
            }
            print("bind", t0, Db.stat(c, "parse count (hard)") - hard0, sum);
        }
    }

    private static void print(String name, long t0, long hardParses, long sum) {
        System.out.printf("%-8s %6d ms  hard parses %5d  sum %d%n",
                name, (System.nanoTime() - t0) / 1_000_000, hardParses, sum);
    }
}
