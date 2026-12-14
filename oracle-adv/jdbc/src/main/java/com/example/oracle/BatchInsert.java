package com.example.oracle;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;

/** 거래 1만 건을 한 건씩 INSERT할 때와 JDBC 배치로 INSERT할 때의 시간과 SQL*Net 왕복 횟수를 비교한다. 끝에서 롤백한다. */
public class BatchInsert {
    static final int ROWS = 10_000;
    static final String SQL =
            "insert into txn (account_no, txn_type, amount, balance_after, txn_at, memo) values (?, 'DEPOSIT', 1000, 0, systimestamp, ?)";

    public static void main(String[] args) throws Exception {
        try (Connection c = Db.connect()) {
            c.setAutoCommit(false); // 기본값 true를 끈다. 켜 두면 INSERT마다 커밋된다.

            long rt0 = Db.stat(c, "SQL*Net roundtrips to/from client");
            long t0 = System.nanoTime();
            try (PreparedStatement ps = c.prepareStatement(SQL)) {
                for (int i = 1; i <= ROWS; i++) {
                    ps.setString(1, String.format("110-%06d", i % 1000 + 1));
                    ps.setString(2, "jdbc single");
                    ps.executeUpdate(); // 한 건마다 데이터베이스에 다녀온다.
                }
            }
            print("single", t0, Db.stat(c, "SQL*Net roundtrips to/from client") - rt0);
            c.rollback();

            rt0 = Db.stat(c, "SQL*Net roundtrips to/from client");
            t0 = System.nanoTime();
            try (PreparedStatement ps = c.prepareStatement(SQL)) {
                for (int i = 1; i <= ROWS; i++) {
                    ps.setString(1, String.format("110-%06d", i % 1000 + 1));
                    ps.setString(2, "jdbc batch");
                    ps.addBatch(); // 모아 두기만 한다.
                    if (i % 1000 == 0) {
                        ps.executeBatch(); // 1,000건을 한 번에 보낸다.
                    }
                }
            }
            print("batch", t0, Db.stat(c, "SQL*Net roundtrips to/from client") - rt0);

            try (Statement st = c.createStatement(); var rs = st.executeQuery(
                    "select count(*) from txn where memo = 'jdbc batch'")) {
                rs.next();
                System.out.println("inserted (before rollback): " + rs.getLong(1));
            }
            c.rollback();
        }
    }

    private static void print(String name, long t0, long roundtrips) {
        System.out.printf("%-7s %5d rows %6d ms  roundtrips %6d%n",
                name, ROWS, (System.nanoTime() - t0) / 1_000_000, roundtrips);
    }
}
