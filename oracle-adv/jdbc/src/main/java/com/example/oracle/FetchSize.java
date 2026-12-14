package com.example.oracle;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/** 거래 10만 건을 읽을 때 페치 크기(fetchSize)에 따라 걸린 시간과 SQL*Net 왕복 횟수가 어떻게 달라지는지 본다. */
public class FetchSize {
    public static void main(String[] args) throws Exception {
        try (Connection c = Db.connect()) {
            for (int size : new int[] {10, 100, 1000}) {
                long rt0 = Db.stat(c, "SQL*Net roundtrips to/from client");
                long t0 = System.nanoTime();
                long rows = 0;
                try (PreparedStatement ps = c.prepareStatement(
                        "select txn_id, account_no, amount from txn where txn_id <= 100000")) {
                    ps.setFetchSize(size); // 한 번 다녀올 때 가져올 행 수
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            rows++;
                        }
                    }
                }
                System.out.printf("fetchSize %5d  rows %d  %5d ms  roundtrips %6d%n", size, rows,
                        (System.nanoTime() - t0) / 1_000_000, Db.stat(c, "SQL*Net roundtrips to/from client") - rt0);
            }
        }
    }
}
