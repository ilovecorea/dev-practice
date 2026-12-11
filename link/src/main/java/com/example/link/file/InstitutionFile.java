package com.example.link.file;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 8편 "대외 기관 역할의 프로그램"에서 만든다.
 * 송신 폴더는 work/file-link/outbox, 은행의 수신 폴더는 work/file-link/inbox 다. 실습 폴더(link-practice)에서 실행한다.
 *
 * 실행: ./gradlew -q installDist 로 빌드한 뒤
 *   java -cp 'build/install/link-practice/lib/*' com.example.link.file.InstitutionFile 단계
 * 단계: make(송신 폴더에 파일 만들기), send(수신 폴더로 보내기, 기본값),
 *       send-cut 바이트수(앞쪽 일부만 보내 전송이 끊긴 파일 만들기)
 */
// 8편 실습: 대외 기관 역할. 하루 동안 처리한 타행 이체 내역을 일괄 파일로 만들어 은행의 수신 폴더로 보낸다.
public class InstitutionFile {

    static final long BUSINESS_DATE = 20261209;
    static final String FILE_NAME = "TRF1_" + BUSINESS_DATE + ".dat";
    static final Path OUTBOX = Path.of("work/file-link/outbox");
    static final Path INBOX = Path.of("work/file-link/inbox");
    static final String FROM = "1002003004005";

    // 대외 기관이 처리한 거래: 거래 고유번호, 입금 계좌번호, 금액, 처리 결과 코드, 처리 시각
    record Processed(long no, String to, long amount, String code, String time) {
    }

    // 401, 402, 101, 501번은 7편 실습의 거래 고유번호를 이어 쓴다. 301번은 대외 기관이 처리하지 않아 파일에 없다.
    static final List<Processed> PROCESSED = List.of(
            new Processed(401, "3333012345678", 100_000, "0000", "09:00:01"),
            new Processed(402, "9999000000001", 100_000, "0101", "09:00:02"),
            new Processed(101, "3333012345678", 100_000, "0000", "09:00:03"),
            new Processed(501, "3333012345678", 100_000, "0000", "09:00:13"),
            new Processed(601, "3333012345678", 50_000, "0000", "10:15:00"),
            new Processed(603, "4444012345678", 70_000, "0000", "11:20:00"),
            new Processed(604, "4444012345678", 30_000, "0000", "13:05:00"),
            new Processed(605, "4444012345678", 20_000, "0000", "14:40:00"),
            new Processed(606, "4444012345678", 10_000, "0000", "15:30:00"));

    public static void main(String[] args) throws IOException {
        String step = args.length > 0 ? args[0] : "send";
        Files.createDirectories(OUTBOX);
        Files.createDirectories(INBOX);
        switch (step) {
            case "make" -> make();
            case "send" -> send();
            case "send-cut" -> sendCut(Integer.parseInt(args[1]));
            default -> throw new IllegalArgumentException("단계는 make, send, send-cut 중 하나입니다: " + step);
        }
    }

    // 송신 폴더에 일괄 파일을 만든다.
    static void make() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Map<String, Object> h = new HashMap<>();
        h.put("recordType", "H");
        h.put("fileCode", "TRF1");
        h.put("businessDate", BUSINESS_DATE);
        h.put("institutionCode", 999);
        h.put("createdAt", LocalDateTime.of(2026, 12, 9, 23, 10, 0));
        h.put("reserved", "");
        line(out, FileLayouts.HEADER.encode(h));
        long total = 0;
        // 일련번호는 1부터 1씩 늘린다. 받는 쪽이 빠진 레코드를 찾을 때 쓴다.
        int seq = 0;
        for (Processed p : PROCESSED) {
            Map<String, Object> d = new HashMap<>();
            d.put("recordType", "D");
            d.put("seq", ++seq);
            d.put("transactionNo", p.no());
            d.put("fromAccount", FROM);
            d.put("toAccount", p.to());
            d.put("amount", p.amount());
            d.put("resultCode", p.code());
            d.put("processedAt", LocalDateTime.parse("2026-12-09T" + p.time()));
            d.put("reserved", "");
            line(out, FileLayouts.DATA.encode(d));
            // 트레일러에 적을 금액 합계. 처리 결과 코드와 상관없이 모든 데이터 레코드의 금액을 더한다.
            total += p.amount();
        }
        Map<String, Object> t = new HashMap<>();
        t.put("recordType", "T");
        t.put("recordCount", seq);
        t.put("totalAmount", total);
        t.put("reserved", "");
        line(out, FileLayouts.TRAILER.encode(t));
        Path file = OUTBOX.resolve(FILE_NAME);
        Files.write(file, out.toByteArray());
        System.out.println("만듦 " + file + " (" + Files.size(file) + "바이트, 데이터 " + seq + "건, 금액 합계 " + total + ")");
    }

    // 임시 이름으로 다 쓴 뒤 최종 이름으로 바꾼다. 받는 쪽은 최종 이름의 파일만 읽는다.
    static void send() throws IOException {
        Path source = OUTBOX.resolve(FILE_NAME);
        Path temp = INBOX.resolve(FILE_NAME + ".tmp");
        Files.copy(source, temp, StandardCopyOption.REPLACE_EXISTING);
        // 이름 바꾸기는 한 번에 끝나므로, 받는 쪽이 쓰는 중인 파일을 최종 이름으로 읽는 일이 없다.
        Files.move(temp, INBOX.resolve(FILE_NAME), StandardCopyOption.ATOMIC_MOVE);
        System.out.println("보냄 " + INBOX.resolve(FILE_NAME) + " (" + Files.size(INBOX.resolve(FILE_NAME)) + "바이트)");
    }

    // 전송이 중간에 끊긴 상황: 앞쪽 일부만 최종 이름으로 써 버린다.
    static void sendCut(int bytes) throws IOException {
        byte[] all = Files.readAllBytes(OUTBOX.resolve(FILE_NAME));
        Files.write(INBOX.resolve(FILE_NAME), Arrays.copyOf(all, bytes));
        System.out.println("끊김 " + INBOX.resolve(FILE_NAME) + " (" + bytes + "바이트만 씀, 원본 " + all.length + "바이트)");
    }

    // 레코드 100바이트 뒤에 줄바꿈(LF) 1바이트를 붙여 한 줄을 쓴다.
    static void line(ByteArrayOutputStream out, byte[] record) {
        out.writeBytes(record);
        out.write('\n');
    }
}
