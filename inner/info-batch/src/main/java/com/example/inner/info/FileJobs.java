package com.example.inner.info;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 6편 정보계 데이터 전달.
 * 추출(extract)은 계정계 쪽에서 core 로 접속해 파일을 만들고, 적재(load)는 정보계 쪽에서 info 로 접속해 파일을 읽는다.
 * 파일은 헤더 레코드(H), 데이터 레코드(D), 트레일러 레코드(T)로 되어 있고, 트레일러의 건수와 합계로 파일이 온전한지 확인한다.
 */
final class FileJobs {

    private static final Path OUT = Path.of("work", "out");
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS");

    private FileJobs() {
    }

    /** 계좌 전체 추출. 고객 이름은 가리고, 주민등록번호는 아예 넘기지 않는다(9편). */
    static void accountExtract(String baseDt) throws SQLException, IOException {
        long t0 = System.currentTimeMillis();
        Files.createDirectories(OUT);
        Path file = OUT.resolve("account_" + baseDt + ".dat");
        long count = 0;
        long sum = 0;
        try (Connection c = Db.core();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT acct_no, cust_id, cust_name, product_cd, status, balance FROM account ORDER BY acct_no");
             BufferedWriter w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            w.write("H|ACCOUNT|" + baseDt + "|" + LocalDateTime.now().format(TS));
            w.newLine();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long bal = rs.getLong("balance");
                    w.write(String.join("|", "D", rs.getString("acct_no"), rs.getString("cust_id"),
                            Masking.name(rs.getString("cust_name")), rs.getString("product_cd"), rs.getString("status"),
                            Long.toString(bal)));
                    w.newLine();
                    count++;
                    sum += bal;
                }
            }
            w.write("T|" + count + "|" + sum);
            w.newLine();
        }
        System.out.printf("계좌 추출: %d건, 잔액 합계 %,d, 파일 %s, %dms%n", count, sum, file, System.currentTimeMillis() - t0);
    }

    static void accountLoad(String fileName) throws SQLException, IOException {
        Body body = read(Path.of(fileName), "ACCOUNT", 6);
        long runId = LoadLog.start("ACCOUNT_LOAD", body.baseDt(), fileName);
        long t0 = System.currentTimeMillis();
        try (Connection c = Db.info()) {
            try (PreparedStatement del = c.prepareStatement("DELETE FROM dw_account WHERE base_dt = ?");
                 PreparedStatement ins = c.prepareStatement("""
                         INSERT INTO dw_account (base_dt, acct_no, cust_id, cust_name, product_cd, status, balance)
                         VALUES (?, ?, ?, ?, ?, ?, ?)""")) {
                del.setString(1, body.baseDt());
                int deleted = del.executeUpdate();
                for (String[] f : body.rows()) {
                    ins.setString(1, body.baseDt());
                    for (int i = 1; i <= 5; i++) {
                        ins.setString(i + 1, f[i]);
                    }
                    ins.setLong(7, Long.parseLong(f[6]));
                    ins.addBatch();
                }
                ins.executeBatch();
                c.commit();
                System.out.printf("계좌 적재: 기준일 %s, 지운 행 %d, 넣은 행 %d, %dms%n", body.baseDt(), deleted, body.rows().size(),
                        System.currentTimeMillis() - t0);
            } catch (SQLException e) {
                c.rollback();
                LoadLog.finish(runId, "FAILED", body.rows().size(), 0, null, e.getMessage());
                throw e;
            }
        }
        LoadLog.finish(runId, "OK", body.rows().size(), body.rows().size(), null, null);
    }

    /** 거래 내역 영업일분 추출. 마감이 끝난 영업일은 더 바뀌지 않으므로 영업일로 잘라 넘긴다. */
    static void txExtract(String bizDt) throws SQLException, IOException {
        long t0 = System.currentTimeMillis();
        Files.createDirectories(OUT);
        Path file = OUT.resolve("tx_" + bizDt + ".dat");
        long count = 0;
        long sum = 0;
        try (Connection c = Db.core();
             PreparedStatement ps = c.prepareStatement("""
                     SELECT tx_no, acct_no, biz_dt, tx_type, amount, channel, tx_ts
                       FROM tx_hist WHERE biz_dt = ? ORDER BY tx_no""");
             BufferedWriter w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            ps.setString(1, bizDt);
            w.write("H|TX|" + bizDt + "|" + LocalDateTime.now().format(TS));
            w.newLine();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long amt = rs.getLong("amount");
                    w.write(String.join("|", "D", rs.getString("tx_no"), rs.getString("acct_no"), rs.getString("biz_dt"),
                            rs.getString("tx_type"), Long.toString(amt), rs.getString("channel"),
                            rs.getTimestamp("tx_ts").toLocalDateTime().format(TS)));
                    w.newLine();
                    count++;
                    sum += amt;
                }
            }
            w.write("T|" + count + "|" + sum);
            w.newLine();
        }
        System.out.printf("거래 추출: 영업일 %s, %d건, 금액 합계 %,d, 파일 %s, %dms%n", bizDt, count, sum, file, System.currentTimeMillis() - t0);
    }

    static void txLoad(String fileName) throws SQLException, IOException {
        Body body = read(Path.of(fileName), "TX", 5);
        long runId = LoadLog.start("TX_LOAD", body.baseDt(), fileName);
        long t0 = System.currentTimeMillis();
        try (Connection c = Db.info()) {
            try (PreparedStatement del = c.prepareStatement("DELETE FROM dw_tx WHERE biz_dt = ?");
                 PreparedStatement ins = c.prepareStatement("""
                         INSERT INTO dw_tx (tx_no, acct_no, biz_dt, tx_type, amount, channel, tx_ts)
                         VALUES (?, ?, ?, ?, ?, ?, ?)""")) {
                del.setString(1, body.baseDt());
                int deleted = del.executeUpdate();
                for (String[] f : body.rows()) {
                    ins.setString(1, f[1]);
                    ins.setString(2, f[2]);
                    ins.setString(3, f[3]);
                    ins.setString(4, f[4]);
                    ins.setLong(5, Long.parseLong(f[5]));
                    ins.setString(6, f[6]);
                    ins.setTimestamp(7, Timestamp.valueOf(LocalDateTime.parse(f[7], TS)));
                    ins.addBatch();
                }
                ins.executeBatch();
                c.commit();
                System.out.printf("거래 적재: 영업일 %s, 지운 행 %d, 넣은 행 %d, %dms%n", body.baseDt(), deleted, body.rows().size(),
                        System.currentTimeMillis() - t0);
            } catch (SQLException e) {
                c.rollback();
                LoadLog.finish(runId, "FAILED", body.rows().size(), 0, null, e.getMessage());
                throw e;
            }
        }
        LoadLog.finish(runId, "OK", body.rows().size(), body.rows().size(), null, null);
    }

    /** DB 직접 적재. 정보계가 원장 테이블을 직접 읽어 넣는다. 파일 단계가 없는 대신 원장 DB 에 부하가 간다. */
    static void txDirect(String bizDt) throws SQLException {
        long runId = LoadLog.start("TX_DIRECT", bizDt, null);
        long t0 = System.currentTimeMillis();
        try (Connection c = Db.info();
             PreparedStatement del = c.prepareStatement("DELETE FROM dw_tx WHERE biz_dt = ?");
             PreparedStatement ins = c.prepareStatement("""
                     INSERT INTO dw_tx (tx_no, acct_no, biz_dt, tx_type, amount, channel, tx_ts)
                     SELECT tx_no, acct_no, biz_dt, tx_type, amount, channel, tx_ts
                       FROM core.tx_hist WHERE biz_dt = ?""")) {
            del.setString(1, bizDt);
            int deleted = del.executeUpdate();
            ins.setString(1, bizDt);
            int inserted = ins.executeUpdate();
            c.commit();
            System.out.printf("거래 직접 적재: 영업일 %s, 지운 행 %d, 넣은 행 %d, %dms%n", bizDt, deleted, inserted,
                    System.currentTimeMillis() - t0);
            LoadLog.finish(runId, "OK", inserted, inserted, null, null);
        }
    }

    /** 파일을 읽고 트레일러의 건수, 합계와 실제 데이터 레코드를 비교한다. 다르면 적재하지 않는다. */
    private static Body read(Path file, String kind, int sumIndex) throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        String[] head = lines.getFirst().split("\\|", -1);
        String[] tail = lines.getLast().split("\\|", -1);
        if (!"H".equals(head[0]) || !kind.equals(head[1]) || !"T".equals(tail[0])) {
            throw new IllegalStateException("파일에 헤더 레코드 또는 트레일러 레코드가 없습니다: " + file);
        }
        List<String[]> rows = lines.subList(1, lines.size() - 1).stream().map(l -> l.split("\\|", -1)).toList();
        long sum = rows.stream().mapToLong(r -> Long.parseLong(r[sumIndex])).sum();
        if (rows.size() != Long.parseLong(tail[1]) || sum != Long.parseLong(tail[2])) {
            throw new IllegalStateException("트레일러와 데이터 레코드가 다릅니다: 트레일러 " + tail[1] + "건 " + tail[2]
                    + ", 실제 " + rows.size() + "건 " + sum);
        }
        return new Body(head[2], rows);
    }

    private record Body(String baseDt, List<String[]> rows) {
    }
}
