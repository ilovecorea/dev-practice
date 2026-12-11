package com.example.link.net;

import com.example.link.message.InquiryRequest;
import com.example.link.message.Messages;
import com.example.link.message.RecordMapper;
import com.example.link.message.TransferRequest;
import com.example.link.message.TransferResponse;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 7편 "모의 대외 기관 서버"에서 만든다. 타행 이체 요청(0200)과 결과 조회 요청(0600)을 받는다.
 * 거래 고유번호의 백의 자리로 장애 상황을 만들고, 입금 계좌번호가 9999 로 시작하면 입금 계좌 없음으로 응답한다.
 *
 * 실행: ./gradlew -q installDist 로 빌드한 뒤
 *   java -cp 'build/install/link-practice/lib/*' com.example.link.net.InterbankServer
 * 환경 변수: MOCK_PORT(기본 9500)
 */
// 7편 실습: 타행 이체와 결과 조회를 받는 모의 대외 기관 서버.
public class InterbankServer {

    static final RecordMapper<TransferRequest> TRANSFER =
            new RecordMapper<>(Messages.TRANSFER_REQUEST, TransferRequest.class);
    static final RecordMapper<InquiryRequest> INQUIRY =
            new RecordMapper<>(Messages.INQUIRY_REQUEST, InquiryRequest.class);
    static final RecordMapper<TransferResponse> RESPONSE =
            new RecordMapper<>(Messages.TRANSFER_RESPONSE, TransferResponse.class);
    static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    // 응답 코드(실습에서 정한 값)
    static final String OK = "0000";            // 정상 처리
    static final String NOT_FOUND = "0003";     // 받은 거래 없음
    static final String IN_PROGRESS = "0004";   // 처리 중
    static final String NO_ACCOUNT = "0101";    // 입금 계좌 없음

    static final String PROCESSING = "처리 중";
    static final Map<Long, String> RESULTS = new HashMap<>(); // 거래 고유번호별 결과(응답 코드 또는 처리 중)
    static final java.util.Set<Long> DROPPED = new java.util.HashSet<>(); // 한 번 무시한 3xx 거래
    static long deposited; // 다른 은행 계좌로 입금한 금액의 합계
    // RESULTS, DROPPED, deposited 를 함께 바꿀 때 잡는 잠금이다.
    static final Object STATE = new Object();

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("MOCK_PORT", "9500"));
        try (ServerSocket server = new ServerSocket(port);
                ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            log("listening on port " + port);
            while (true) {
                Socket socket = server.accept();
                pool.submit(() -> serve(socket));
            }
        }
    }

    static void serve(Socket socket) {
        Object writeLock = new Object();
        try (socket; InputStream in = socket.getInputStream(); OutputStream out = socket.getOutputStream();
                ExecutorService workers = Executors.newVirtualThreadPerTaskExecutor()) {
            byte[] message;
            while ((message = FrameCodec.read(in)) != null) {
                // 전문의 첫 4바이트가 전문 종별 코드다. 종별에 따라 읽을 레이아웃이 다르다.
                String type = new String(message, 0, 4, StandardCharsets.US_ASCII);
                byte[] m = message;
                workers.submit(() -> {
                    TransferResponse res = type.equals("0600") ? inquiry(INQUIRY.fromMessage(m)) : transfer(TRANSFER.fromMessage(m));
                    // null 이면 요청이 유실된 상황이라 응답하지 않는다.
                    if (res == null) {
                        return null;
                    }
                    synchronized (writeLock) {
                        FrameCodec.write(out, RESPONSE.toMessage(res));
                    }
                    log("sent no=" + res.transactionNo() + " type=" + res.messageType() + " code=" + res.responseCode());
                    return null;
                });
            }
        } catch (Exception e) {
            log("error " + e);
        }
    }

    // 거래 고유번호로 장애 상황을 만든다.
    // 1xx: 처리는 바로 하고 응답이 2.5초 늦다. 3xx: 처음 한 번은 요청이 도착하지 않은 것처럼 무시한다. 5xx: 처리에 4초 걸린다.
    static TransferResponse transfer(TransferRequest req) throws InterruptedException {
        long no = req.transactionNo();
        synchronized (STATE) {
            // Set.add 는 처음 넣을 때만 true 다. 같은 3xx 번호가 다시 오면 무시하지 않고 아래로 내려간다.
            if (no / 100 == 3 && DROPPED.add(no)) {
                log("no=" + no + " 받지 못한 것으로 처리(요청 유실)");
                return null;
            }
            // 결과 조회가 먼저 와서 '받은 거래 없음'으로 기록된 번호도 여기에 걸린다. 뒤늦게 도착한 원거래를 입금하지 않는다.
            if (RESULTS.containsKey(no)) {
                log("no=" + no + " 이미 결과가 있는 거래라 처리하지 않음: " + RESULTS.get(no));
                return response(req, RESULTS.get(no));
            }
            // 처리를 시작했다고 먼저 기록한다. 처리 도중에 결과 조회가 오면 '처리 중'으로 응답한다.
            RESULTS.put(no, PROCESSING);
        }
        log("recv no=" + no + " to=" + req.toAccount() + " amount=" + req.amount());
        if (no / 100 == 5) {
            Thread.sleep(4000);
        }
        String code;
        synchronized (STATE) {
            if (req.toAccount().startsWith("9999")) {
                code = NO_ACCOUNT;
                log("no=" + no + " 입금 계좌 없음");
            } else {
                code = OK;
                deposited += req.amount();
                log("no=" + no + " 입금 처리, 입금 합계 " + deposited);
            }
            RESULTS.put(no, code);
        }
        if (no / 100 == 1) {
            Thread.sleep(2500);
        }
        return response(req, code);
    }

    // 결과 조회: 원거래의 결과를 돌려준다. 받은 적 없는 거래는 '거래 없음'을 기록해, 뒤늦게 도착해도 처리하지 않는다.
    static TransferResponse inquiry(InquiryRequest req) {
        long orig = req.originalNo();
        String code;
        synchronized (STATE) {
            String result = RESULTS.get(orig);
            // '받은 거래 없음'이라고 답한 뒤에 그 거래를 처리하면, 은행은 출금을 취소했는데 입금이 된다. 그래서 답을 기록해 둔다.
            if (result == null) {
                RESULTS.put(orig, NOT_FOUND);
                code = NOT_FOUND;
            } else if (result.equals(PROCESSING)) {
                code = IN_PROGRESS;
            } else {
                code = result;
            }
        }
        log("recv inquiry no=" + req.transactionNo() + " 원거래 no=" + orig + " -> " + code);
        // 결과 조회 응답은 응답 코드만 쓰고, 계좌번호와 금액 필드는 빈 값으로 보낸다.
        return new TransferResponse("0610", req.workCode(), req.transactionNo(), now(), code, "",
                "", 0, "", now(), "");
    }

    static TransferResponse response(TransferRequest req, String code) {
        return new TransferResponse("0210", req.workCode(), req.transactionNo(), now(), code, "",
                req.toAccount(), req.amount(), req.receiverName(), now(), "");
    }

    static LocalDateTime now() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }

    static void log(String text) {
        System.out.println(LocalTime.now().format(TIME) + " [기관] " + text);
    }
}
