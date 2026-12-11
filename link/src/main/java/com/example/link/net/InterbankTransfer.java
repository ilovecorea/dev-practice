package com.example.link.net;

import com.example.link.message.InquiryRequest;
import com.example.link.message.Messages;
import com.example.link.message.RecordMapper;
import com.example.link.message.TransferRequest;
import com.example.link.message.TransferResponse;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 7편 "계정계 이체 처리"에서 만든다. InterbankServer 를 먼저 실행해 둔다.
 * 이체 다섯 건을 차례로 보낸 뒤, 결과 미확정 거래가 남아 있으면 결과 조회를 최대 3회 되풀이한다.
 * 계정계의 잔액과 거래 내역은 실습이라 데이터베이스 없이 메모리에 둔다.
 *
 * 실행: ./gradlew -q installDist 로 빌드한 뒤
 *   java -cp 'build/install/link-practice/lib/*' com.example.link.net.InterbankTransfer
 * 환경 변수: MOCK_HOST(기본 localhost), MOCK_PORT(기본 9500), TIMEOUT_MS(기본 2000, 응답 대기 시간)
 */
// 7편 실습: 계정계의 출금과 대외 기관 이체 요청을 이어 처리하고, 결과가 확정되지 않은 거래를 결과 조회로 마무리한다.
public class InterbankTransfer {

    static final RecordMapper<TransferRequest> TRANSFER =
            new RecordMapper<>(Messages.TRANSFER_REQUEST, TransferRequest.class);
    static final RecordMapper<InquiryRequest> INQUIRY =
            new RecordMapper<>(Messages.INQUIRY_REQUEST, InquiryRequest.class);
    static final long START = System.nanoTime();
    static final String FROM = "1002003004005";

    // 타행 이체 거래의 상태. 응답을 받지 못한 거래는 완료도 출금 취소도 아닌 '결과 미확정'으로 둔다.
    enum Status {
        REQUESTED("응답 대기"), UNKNOWN("결과 미확정"), DONE("완료"), REVERSED("출금 취소");

        final String label;

        Status(String label) {
            this.label = label;
        }
    }

    // 계정계에 남는 타행 이체 거래 한 건
    static final class Transfer {
        final long no;
        final String to;
        final long amount;
        Status status = Status.REQUESTED;
        String lastCode = "";

        Transfer(long no, String to, long amount) {
            this.no = no;
            this.to = to;
            this.amount = amount;
        }
    }

    static long balance = 1_000_000; // 출금 계좌 잔액
    static final List<Transfer> TRANSFERS = new ArrayList<>();
    // 결과 조회 요청의 거래 고유번호. 이체 거래와 다른 번호를 쓰려고 801번부터 센다.
    static long inquirySeq = 800;

    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("MOCK_HOST", "localhost");
        int port = Integer.parseInt(System.getenv().getOrDefault("MOCK_PORT", "9500"));
        int timeoutMs = Integer.parseInt(System.getenv().getOrDefault("TIMEOUT_MS", "2000"));
        try (LinkChannel link = new LinkChannel(host, port, timeoutMs, InterbankTransfer::log)) {
            log("시작 잔액 " + balance);
            transfer(link, 401, "3333012345678", 100_000); // 정상
            transfer(link, 402, "9999000000001", 100_000); // 입금 계좌 없음
            transfer(link, 101, "3333012345678", 100_000); // 처리했지만 응답이 늦음
            transfer(link, 301, "3333012345678", 100_000); // 요청 유실
            transfer(link, 501, "3333012345678", 100_000); // 처리가 늦음
            printTransfers();

            for (int round = 1; round <= 3 && hasUnknown(); round++) {
                log("결과 조회 " + round + "회차");
                reconcile(link);
                printTransfers();
                if (hasUnknown()) {
                    // 대외 기관이 처리 중인 거래가 끝날 시간을 두고 다음 회차에 다시 조회한다.
                    Thread.sleep(3000);
                }
            }
            // 유실된 줄 알았던 301번 요청이 결과 조회 뒤에 뒤늦게 도착한 상황을 만든다. 출금은 하지 않고 전문만 보낸다.
            log("no=301 요청이 뒤늦게 도착한 상황");
            TransferResponse late = link.call(301, TRANSFER.toMessage(new TransferRequest("0200", "TRF1", 301, now(), "", "",
                    FROM, 999, "3333012345678", 100_000, "홍길동", "", "")));
            log("no=301 응답 코드 " + (late == null ? "없음" : late.responseCode()));
            Thread.sleep(1000); // 늦게 오는 응답을 확인하려고 1초 더 연결을 유지한다.
        }
        log("끝");
    }

    // 1) 출금 2) 대외 기관 이체 요청 3) 응답에 따라 완료, 출금 취소, 결과 미확정
    static void transfer(LinkChannel link, long no, String to, long amount) throws Exception {
        Transfer t = new Transfer(no, to, amount);
        TRANSFERS.add(t);
        // 대외 기관에 요청하기 전에 먼저 출금한다. 요청한 뒤에 출금하면 입금은 끝났는데 잔액이 모자랄 수 있다.
        // 실습은 잔액 확인을 생략했다.
        balance -= amount;
        log("no=" + no + " 출금 " + amount + ", 잔액 " + balance);
        TransferRequest req = new TransferRequest("0200", "TRF1", no, now(), "", "",
                FROM, 999, to, amount, "홍길동", "", "");
        TransferResponse res = link.call(no, TRANSFER.toMessage(req));
        if (res == null) {
            // 응답이 없다고 출금을 취소하지 않는다. 대외 기관이 이미 입금했을 수 있다.
            t.status = Status.UNKNOWN;
            log("no=" + no + " 응답 없음, 출금은 그대로 두고 결과 미확정");
        } else {
            apply(t, res.responseCode());
        }
    }

    // 결과가 확정되지 않은 거래마다 결과 조회를 보낸다.
    static void reconcile(LinkChannel link) throws Exception {
        for (Transfer t : TRANSFERS) {
            if (t.status != Status.UNKNOWN) {
                continue;
            }
            long no = ++inquirySeq;
            // 조회 요청은 새 거래 고유번호로 보내고, 결과를 물을 원거래 번호를 originalNo 에 담는다.
            InquiryRequest req = new InquiryRequest("0600", "TRF1", no, now(), "", "", t.no, "");
            TransferResponse res = link.call(no, INQUIRY.toMessage(req));
            if (res == null) {
                log("no=" + t.no + " 결과 조회도 응답 없음, 다음 회차에 다시 조회");
            // 0004 처리 중: 결과가 아직 없으므로 상태를 바꾸지 않는다.
            } else if (res.responseCode().equals("0004")) {
                t.lastCode = res.responseCode();
                log("no=" + t.no + " 대외 기관에서 처리 중, 다음 회차에 다시 조회");
            // 0003 받은 거래 없음: 대외 기관이 뒤늦게 받아도 처리하지 않으므로 출금을 취소해도 된다.
            } else if (res.responseCode().equals("0003")) {
                t.lastCode = res.responseCode();
                reverse(t, "대외 기관이 받은 거래 없음");
            } else {
                apply(t, res.responseCode());
            }
        }
    }

    // 원거래의 응답 코드로 상태를 확정한다. 0000 이면 완료이고, 그 밖의 코드는 입금되지 않은 것이라 출금을 취소한다.
    static void apply(Transfer t, String code) {
        t.lastCode = code;
        if (code.equals("0000")) {
            t.status = Status.DONE;
            log("no=" + t.no + " 응답 코드 0000, 이체 완료");
        } else {
            reverse(t, "응답 코드 " + code);
        }
    }

    // 출금한 금액을 잔액에 되돌린다.
    static void reverse(Transfer t, String reason) {
        balance += t.amount;
        t.status = Status.REVERSED;
        log("no=" + t.no + " " + reason + ", 출금 취소, 잔액 " + balance);
    }

    static boolean hasUnknown() {
        return TRANSFERS.stream().anyMatch(t -> t.status == Status.UNKNOWN);
    }

    static void printTransfers() {
        StringBuilder sb = new StringBuilder("거래 상태:");
        for (Transfer t : TRANSFERS) {
            sb.append(" ").append(t.no).append("=").append(t.status.label);
        }
        log(sb + ", 잔액 " + balance);
    }

    static LocalDateTime now() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }

    static synchronized void log(String text) {
        System.out.printf("%5d ms  %s%n", TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - START), text);
    }
}
