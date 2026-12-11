package com.example.link.net;

import com.example.link.message.CancelRequest;
import com.example.link.message.Messages;
import com.example.link.message.RecordMapper;
import com.example.link.message.TransferRequest;
import com.example.link.message.TransferResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 6편 "재전송", "망 취소", "연결 차단"의 클라이언트다. FailureServer 를 먼저 실행해 둔다.
 * 응답은 5편처럼 받는 스레드가 읽고, 거래 고유번호로 짝을 찾는다.
 *
 * 실행: ./gradlew -q installDist 로 빌드한 뒤
 *   java -cp 'build/install/link-practice/lib/*' com.example.link.net.FailureClient 단계
 * 단계: new-number(새 번호로 다시 보내기, 기본값), resend(같은 번호로 다시 보내기),
 *       cancel(원거래 처리 전 망 취소), cancel-applied(원거래 처리 후 망 취소), block(연결 차단)
 * 환경 변수: MOCK_HOST(기본 localhost), MOCK_PORT(기본 9400), TIMEOUT_MS(기본 2000, 응답 대기 시간)
 */
// 6편 실습: 응답을 받지 못한 이체를 새 번호로 다시 보내기, 같은 번호로 다시 보내기, 망 취소하기, 연결 차단하기.
public class FailureClient {

    static final RecordMapper<TransferRequest> TRANSFER =
            new RecordMapper<>(Messages.TRANSFER_REQUEST, TransferRequest.class);
    static final RecordMapper<CancelRequest> CANCEL =
            new RecordMapper<>(Messages.CANCEL_REQUEST, CancelRequest.class);
    static final RecordMapper<TransferResponse> RESPONSE =
            new RecordMapper<>(Messages.TRANSFER_RESPONSE, TransferResponse.class);
    static final long START = System.nanoTime();
    static final int MAX_RESEND = 2;          // 같은 번호로 다시 보내는 최대 횟수
    static final int BLOCK_AFTER = 3;         // 응답을 연속으로 이만큼 받지 못하면 새 거래를 보내지 않는다

    static int timeoutMs;
    static OutputStream out;
    // 응답을 기다리는 거래 목록. 거래 고유번호로 응답의 짝을 찾는다.
    static final Map<Long, CompletableFuture<TransferResponse>> PENDING = new ConcurrentHashMap<>();

    public static void main(String[] args) throws Exception {
        String step = args.length > 0 ? args[0] : "new-number";
        String host = System.getenv().getOrDefault("MOCK_HOST", "localhost");
        int port = Integer.parseInt(System.getenv().getOrDefault("MOCK_PORT", "9400"));
        timeoutMs = Integer.parseInt(System.getenv().getOrDefault("TIMEOUT_MS", "2000"));
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), timeoutMs);
            out = socket.getOutputStream();
            startReceiver(socket);
            switch (step) {
                case "new-number" -> newNumber();
                case "resend" -> resend();
                // 103번은 서버가 처리를 늦게 하는 번호라, 망 취소가 원거래 처리보다 먼저 들어간다.
                case "cancel" -> cancel(103);
                // 201번은 서버가 처리를 마치고 응답만 늦게 하는 번호라, 망 취소가 원거래 처리 뒤에 들어간다.
                case "cancel-applied" -> cancel(201);
                case "block" -> block();
                default -> System.out.println("사용법: new-number | resend | cancel | cancel-applied | block");
            }
            Thread.sleep(1000); // 늦게 오는 응답을 확인하려고 1초 더 연결을 유지한다.
        }
        log("끝");
    }

    // 잘못된 방법: 응답을 받지 못한 거래를 새 거래 고유번호로 다시 보낸다.
    static void newNumber() throws Exception {
        // 서버는 101번과 301번을 다른 거래로 보므로 둘 다 입금한다. 이체가 두 번 된다.
        if (call(transfer(101)) == null) {
            log("no=101 응답 없음, 새 번호 301로 다시 보냄");
            call(transfer(301));
        }
    }

    // 같은 거래 고유번호로 다시 보낸다. 대외 기관은 같은 번호의 거래를 한 번만 처리해야 한다.
    static void resend() throws Exception {
        TransferResponse res = call(transfer(102));
        // 응답이 없다는 것은 처리되지 않았다는 뜻이 아니다. 같은 번호로 물어야 서버가 처음 요청의 결과를 돌려준다.
        for (int i = 1; res == null && i <= MAX_RESEND; i++) {
            log("no=102 응답 없음, 같은 번호로 다시 보냄(" + i + "회)");
            res = call(transfer(102));
        }
        if (res == null) {
            log("no=102 다시 보내도 응답 없음, 망 취소 대상");
        }
    }

    // 응답을 받지 못한 거래를 망 취소한다. 취소 요청은 새 거래 고유번호를 쓰고, 원거래 번호를 담는다.
    static void cancel(long no) throws Exception {
        if (call(transfer(no)) != null) {
            return;
        }
        log("no=" + no + " 응답 없음, 망 취소 요청 보냄");
        // 취소 요청 번호는 실습에서 9xx 로 잡았다. 103번의 취소는 903번, 201번의 취소는 901번이다.
        CancelRequest req = new CancelRequest("0400", "TRF1", 900 + no % 100, now(), "", "",
                no, "1002003004005", 50_000, "");
        TransferResponse res = call(req.transactionNo(), CANCEL.toMessage(req));
        if (res == null) {
            log("망 취소도 응답 없음, 결과 확인 대상");
        }
    }

    // 응답을 연속으로 BLOCK_AFTER 번 받지 못하면, 남은 거래를 보내지 않고 연결 차단 상태로 둔다.
    static void block() throws Exception {
        int failures = 0;
        for (long no = 111; no <= 115; no++) {
            if (failures >= BLOCK_AFTER) {
                log("no=" + no + " 연결 차단 상태라 보내지 않음");
                continue;
            }
            if (call(transfer(no)) == null) {
                failures++;
                log("연속 응답 없음 " + failures + "회");
            } else {
                // 응답을 한 번이라도 받으면 연속 횟수를 다시 센다.
                failures = 0;
            }
        }
    }

    static TransferRequest transfer(long no) {
        return new TransferRequest("0200", "TRF1", no, now(), "", "",
                "1002003004005", 999, "3333012345678", 50_000, "홍길동", "", "");
    }

    static TransferResponse call(TransferRequest req) throws Exception {
        return call(req.transactionNo(), TRANSFER.toMessage(req));
    }

    // 전문을 보내고 응답 대기 시간까지 기다린다. 응답이 없으면 null 을 돌려준다.
    static TransferResponse call(long no, byte[] message) throws Exception {
        CompletableFuture<TransferResponse> future = new CompletableFuture<>();
        // 전문을 쓰기 전에 목록에 먼저 넣는다. 응답이 먼저 와도 짝을 찾을 수 있다.
        PENDING.put(no, future);
        long sentAt = System.nanoTime();
        synchronized (out) {
            FrameCodec.write(out, message);
        }
        log("sent no=" + no);
        try {
            TransferResponse res = future.get(timeoutMs, TimeUnit.MILLISECONDS);
            log("no=" + no + " 응답 코드 " + res.responseCode() + " (" + elapsed(sentAt) + " ms)");
            return res;
        } catch (java.util.concurrent.TimeoutException e) {
            // 기다리기를 그만둔 거래는 목록에서 지운다. 그 뒤에 온 응답은 짝이 없는 응답으로 로그에 남는다.
            PENDING.remove(no);
            log("no=" + no + " 응답 대기 시간 초과");
            return null;
        }
    }

    // 받는 스레드. 연결에서 응답을 계속 읽어, 거래 고유번호가 같은 거래에 넘겨준다.
    static void startReceiver(Socket socket) {
        Thread.ofVirtual().start(() -> {
            try {
                InputStream in = socket.getInputStream();
                byte[] message;
                while ((message = FrameCodec.read(in)) != null) {
                    TransferResponse res = RESPONSE.fromMessage(message);
                    CompletableFuture<TransferResponse> f = PENDING.remove(res.transactionNo());
                    if (f == null) {
                        log("짝이 없는 응답 no=" + res.transactionNo() + " 응답 코드 " + res.responseCode());
                    } else {
                        f.complete(res);
                    }
                }
            } catch (IOException e) {
                if (!socket.isClosed()) {
                    log("받는 스레드 오류: " + e);
                }
            }
        });
    }

    static LocalDateTime now() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }

    static long elapsed(long since) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - since);
    }

    static synchronized void log(String text) {
        System.out.printf("%5d ms  %s%n", elapsed(START), text);
    }
}
