package com.example.link.net;

import com.example.link.message.Messages;
import com.example.link.message.RecordMapper;
import com.example.link.message.TransferRequest;
import com.example.link.message.TransferResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 5편 "동기 방식으로 주고받기", "비동기 방식으로 주고받기"의 클라이언트다.
 * AsyncTransferServer 를 먼저 실행해 둔다.
 *
 * 실행: ./gradlew -q installDist 로 빌드한 뒤
 *   java -cp 'build/install/link-practice/lib/*' com.example.link.net.MatchingClient 단계
 * 단계: sync(동기, 기본값), async(비동기)
 * 환경 변수: MOCK_HOST(기본 localhost), MOCK_PORT(기본 9300), TIMEOUT_MS(기본 2000, 응답 대기 시간)
 */
// 5편 실습: 이체 요청 10건을 동기 방식과 비동기 방식으로 보내고, 거래 고유번호로 응답의 짝을 맞춘다.
public class MatchingClient {

    static final RecordMapper<TransferRequest> REQUEST =
            new RecordMapper<>(Messages.TRANSFER_REQUEST, TransferRequest.class);
    static final RecordMapper<TransferResponse> RESPONSE =
            new RecordMapper<>(Messages.TRANSFER_RESPONSE, TransferResponse.class);
    static final int COUNT = 10;
    // 로그의 경과 시간을 재는 기준 시각이다.
    static final long START = System.nanoTime();

    // 거래 고유번호는 요청마다 1씩 늘린다. 실제 업무에서는 대외 기관과 정한 범위 안에서 겹치지 않게 만든다.
    static final AtomicLong SEQ = new AtomicLong();

    public static void main(String[] args) throws Exception {
        String step = args.length > 0 ? args[0] : "sync";
        String host = System.getenv().getOrDefault("MOCK_HOST", "localhost");
        int port = Integer.parseInt(System.getenv().getOrDefault("MOCK_PORT", "9300"));
        int timeoutMs = Integer.parseInt(System.getenv().getOrDefault("TIMEOUT_MS", "2000"));
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), timeoutMs);
            switch (step) {
                case "sync" -> sync(socket, timeoutMs);
                case "async" -> async(socket, timeoutMs);
                default -> System.out.println("사용법: sync | async");
            }
        }
        log("끝");
    }

    static TransferRequest request() {
        return new TransferRequest("0200", "TRF1", SEQ.incrementAndGet(),
                LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS), "", "",
                "1002003004005", 999, "3333012345678", 10_000, "홍길동", "", "");
    }

    // 동기: 요청 하나를 보내고 그 응답을 받은 뒤에 다음 요청을 보낸다.
    static void sync(Socket socket, int timeoutMs) throws IOException {
        OutputStream out = socket.getOutputStream();
        InputStream in = socket.getInputStream();
        for (int i = 0; i < COUNT; i++) {
            TransferRequest req = request();
            long sentAt = System.nanoTime();
            FrameCodec.write(out, REQUEST.toMessage(req));
            // 거래마다 마감 시각을 따로 잡는다. setSoTimeout 은 읽기 한 번의 대기 시간이라,
            // 다른 거래의 응답을 받아 버리고 다시 읽을 때는 남은 시간만큼만 기다려야 한다.
            long deadline = sentAt + TimeUnit.MILLISECONDS.toNanos(timeoutMs);
            while (true) {
                long remainMs = TimeUnit.NANOSECONDS.toMillis(deadline - System.nanoTime());
                if (remainMs <= 0) {
                    log("no=" + req.transactionNo() + " 응답 대기 시간 초과");
                    break;
                }
                socket.setSoTimeout((int) remainMs);
                TransferResponse res;
                try {
                    res = RESPONSE.fromMessage(FrameCodec.read(in));
                // 타임아웃이 나도 연결은 그대로다. 늦은 응답은 같은 연결로 들어와 다음 거래가 읽는다.
                } catch (SocketTimeoutException e) {
                    log("no=" + req.transactionNo() + " 응답 대기 시간 초과");
                    break;
                }
                // 응답의 거래 고유번호가 보낸 요청과 같을 때만 이 요청의 응답으로 받는다.
                if (res.transactionNo() == req.transactionNo()) {
                    log("no=" + req.transactionNo() + " 응답 받음 (" + elapsed(sentAt) + " ms)");
                    break;
                }
                // 보낸 요청과 번호가 다른 응답은 이 요청의 응답으로 쓰지 않는다.
                log("no=" + req.transactionNo() + " 을 기다리다 no=" + res.transactionNo() + " 의 응답을 받아 버림");
            }
        }
    }

    // 응답을 기다리는 거래 한 건. 받는 스레드가 future 를 완료하면 보낸 쪽이 응답을 받는다.
    record Pending(long transactionNo, long sentAt, CompletableFuture<TransferResponse> future) {
    }

    // 비동기: 응답을 기다리지 않고 요청을 모두 보내고, 받는 스레드가 거래 고유번호로 짝을 찾는다.
    static void async(Socket socket, int timeoutMs) throws Exception {
        OutputStream out = socket.getOutputStream();
        InputStream in = socket.getInputStream();
        // 응답을 기다리는 거래 목록. 보내는 스레드와 받는 스레드가 함께 쓰므로 ConcurrentHashMap 이다.
        Map<Long, Pending> pending = new ConcurrentHashMap<>();

        Thread receiver = Thread.ofVirtual().start(() -> {
            try {
                byte[] message;
                while ((message = FrameCodec.read(in)) != null) {
                    TransferResponse res = RESPONSE.fromMessage(message);
                    // 목록에서 꺼내면서 지운다. 같은 번호의 응답이 한 번 더 와도 두 번 처리되지 않는다.
                    Pending p = pending.remove(res.transactionNo());
                    if (p == null) {
                        log("짝이 없는 응답 no=" + res.transactionNo() + " 을 받아 버림");
                    } else {
                        p.future().complete(res);
                    }
                }
            } catch (IOException e) {
                // 끝낼 때 소켓을 닫아서 난 예외는 오류로 적지 않는다.
                if (!socket.isClosed()) {
                    log("받는 스레드 오류: " + e);
                }
            }
        });

        List<CompletableFuture<TransferResponse>> futures = new ArrayList<>();
        for (int i = 0; i < COUNT; i++) {
            TransferRequest req = request();
            Pending p = new Pending(req.transactionNo(), System.nanoTime(), new CompletableFuture<>());
            // 요청을 쓰기 전에 목록에 먼저 넣는다. 나중에 넣으면 응답이 먼저 와서 짝을 찾지 못할 수 있다.
            if (pending.putIfAbsent(p.transactionNo(), p) != null) {
                throw new IllegalStateException("응답을 기다리는 거래 고유번호가 이미 있습니다: " + p.transactionNo());
            }
            // 길이 헤더와 전문이 다른 스레드의 쓰기와 섞이지 않게 한다.
            synchronized (out) {
                FrameCodec.write(out, REQUEST.toMessage(req));
            }
            // 응답 대기 시간이 지나면 기다리는 목록에서 지운다. 그 뒤에 온 응답은 짝이 없는 응답이 된다.
            CompletableFuture<TransferResponse> done = p.future().orTimeout(timeoutMs, TimeUnit.MILLISECONDS).whenComplete((res, ex) -> {
                if (ex != null) {
                    pending.remove(p.transactionNo());
                    log("no=" + p.transactionNo() + " 응답 대기 시간 초과");
                } else {
                    log("no=" + p.transactionNo() + " 응답 받음 (" + elapsed(p.sentAt()) + " ms)");
                }
            });
            futures.add(done);
        }
        log("요청 " + COUNT + "건 보냄");

        // 응답을 받았든 대기 시간을 넘겼든, 열 건이 모두 끝날 때까지 기다린다.
        CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).exceptionally(ex -> null).join();
        log("응답을 기다리는 거래 " + pending.size() + "건");
        Thread.sleep(1000); // 늦게 오는 응답을 확인하려고 1초 더 연결을 유지한다.
        socket.close();
        receiver.join();
    }

    static long elapsed(long since) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - since);
    }

    static synchronized void log(String text) {
        System.out.printf("%5d ms  %s%n", elapsed(START), text);
    }
}
