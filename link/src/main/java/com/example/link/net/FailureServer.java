package com.example.link.net;

import com.example.link.message.CancelRequest;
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
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 6편 "응답을 받지 못한 거래"의 모의 대외 기관 서버다.
 * 거래 고유번호의 백의 자리로 장애 상황을 만든다. 1xx 는 처리가 늦고, 2xx 는 처리는 바로 하고 응답만 늦다.
 *
 * 실행: ./gradlew -q installDist 로 빌드한 뒤
 *   java -cp 'build/install/link-practice/lib/*' com.example.link.net.FailureServer
 * 환경 변수: MOCK_PORT(기본 9400)
 */
// 6편 실습: 같은 거래 고유번호의 요청을 두 번 처리하지 않고, 망 취소를 처리하는 모의 대외 기관 서버.
public class FailureServer {

    static final RecordMapper<TransferRequest> TRANSFER =
            new RecordMapper<>(Messages.TRANSFER_REQUEST, TransferRequest.class);
    static final RecordMapper<CancelRequest> CANCEL =
            new RecordMapper<>(Messages.CANCEL_REQUEST, CancelRequest.class);
    static final RecordMapper<TransferResponse> RESPONSE =
            new RecordMapper<>(Messages.TRANSFER_RESPONSE, TransferResponse.class);
    static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    // 응답 코드(실습에서 정한 값): 0000 정상, 0002 취소된 거래라 처리하지 않음
    static final String OK = "0000";
    static final String CANCELLED = "0002";

    // 거래 고유번호별 처리 결과(응답 코드). 같은 번호로 다시 온 요청은 이 결과를 돌려준다.
    static final Map<Long, CompletableFuture<String>> RESULTS = new HashMap<>();
    // 망 취소를 받은 원거래의 거래 고유번호. 원거래보다 취소가 먼저 처리된 경우도 여기에 남는다.
    static final Set<Long> CANCELLED_NOS = new HashSet<>();
    static long balance; // 입금 계좌에 들어온 금액의 합계
    // RESULTS, CANCELLED_NOS, balance 를 함께 바꿀 때 잡는 잠금이다.
    static final Object STATE = new Object();

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("MOCK_PORT", "9400"));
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
                // 전문의 첫 4바이트가 전문 종별 코드다. 종별에 따라 읽을 레이아웃이 달라 먼저 꺼낸다.
                String type = new String(message, 0, 4, StandardCharsets.US_ASCII);
                byte[] m = message;
                workers.submit(() -> {
                    // 0400 은 망 취소 요청이고, 그 밖은 이체 요청으로 읽는다.
                    TransferResponse res = type.equals("0400") ? cancel(CANCEL.fromMessage(m)) : transfer(TRANSFER.fromMessage(m));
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

    // 거래 고유번호가 1xx면 처리가 2.5초 늦고, 2xx면 처리는 바로 하지만 응답이 2.5초 늦다.
    static TransferResponse transfer(TransferRequest req) throws InterruptedException {
        long no = req.transactionNo();
        CompletableFuture<String> mine = new CompletableFuture<>();
        CompletableFuture<String> first;
        synchronized (STATE) {
            // 같은 번호가 이미 있으면 넣지 않고 먼저 온 요청의 결과를 받는다. 번호 하나에 처리는 한 번만 한다.
            first = RESULTS.putIfAbsent(no, mine);
        }
        if (first != null) {
            log("recv no=" + no + " 이미 받은 거래 고유번호라 처음 요청의 결과를 기다려 돌려줌");
            // 처음 요청이 아직 처리 중이면 끝날 때까지 기다렸다가 같은 응답 코드를 돌려준다.
            return response(req, "0210", first.join());
        }
        log("recv no=" + no + " amount=" + req.amount());
        if (no / 100 == 1) {
            Thread.sleep(2500);
        }
        String code;
        synchronized (STATE) {
            // 처리가 늦는 동안 망 취소가 먼저 들어왔으면 입금하지 않는다.
            if (CANCELLED_NOS.contains(no)) {
                code = CANCELLED;
                log("no=" + no + " 이미 망 취소된 거래라 처리하지 않음");
            } else {
                code = OK;
                balance += req.amount();
                log("no=" + no + " 입금 처리, 입금 합계 " + balance);
            }
        }
        // 같은 번호로 다시 온 요청이 기다리고 있으면 이때 결과를 받는다.
        mine.complete(code);
        if (no / 100 == 2) {
            Thread.sleep(2500);
        }
        return response(req, "0210", code);
    }

    // 망 취소 요청을 처리한다. 원거래의 상태에 따라 세 가지로 나뉜다.
    static TransferResponse cancel(CancelRequest req) {
        long orig = req.originalNo();
        log("recv cancel no=" + req.transactionNo() + " 원거래 no=" + orig);
        synchronized (STATE) {
            CompletableFuture<String> result = RESULTS.get(orig);
            // 취소 요청이 두 번 와도 입금 합계를 두 번 빼지 않는다.
            if (CANCELLED_NOS.contains(orig)) {
                log("원거래 no=" + orig + " 는 이미 취소되어 있음");
            // 원거래를 이미 입금 처리했으면 입금을 되돌린다.
            } else if (result != null && result.isDone() && result.join().equals(OK)) {
                balance -= req.amount();
                CANCELLED_NOS.add(orig);
                log("원거래 no=" + orig + " 입금 취소, 입금 합계 " + balance);
            } else {
                // 원거래를 아직 받지 못했거나 처리 중이면, 취소를 먼저 기록해 원거래를 처리하지 않게 한다.
                CANCELLED_NOS.add(orig);
                log("원거래 no=" + orig + " 처리 전이라 취소만 기록, 입금 합계 " + balance);
            }
        }
        // 세 경우 모두 취소 요청에는 정상으로 응답한다. 어느 경우든 원거래는 입금되지 않은 상태로 끝난다.
        return new TransferResponse("0410", req.workCode(), req.transactionNo(), now(), OK, "",
                "", req.amount(), "", now(), "");
    }

    static TransferResponse response(TransferRequest req, String type, String code) {
        return new TransferResponse(type, req.workCode(), req.transactionNo(), now(), code, "",
                req.toAccount(), req.amount(), req.receiverName(), now(), "");
    }

    static LocalDateTime now() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }

    static void log(String text) {
        System.out.println(LocalTime.now().format(TIME) + " [mock] " + text);
    }
}
