package com.example.link.net;

import com.example.link.message.Messages;
import com.example.link.message.RecordMapper;
import com.example.link.message.TransferRequest;
import com.example.link.message.TransferResponse;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 5편 "실습 서버와 클라이언트"의 모의 대외 기관 서버다.
 * 요청을 읽을 때마다 가상 스레드 하나에 처리를 맡기고 바로 다음 요청을 읽는다.
 * 그래서 응답의 순서가 요청의 순서와 달라지고, 클라이언트는 거래 고유번호로 짝을 찾아야 한다.
 *
 * 실행: ./gradlew -q installDist 로 빌드한 뒤
 *   java -cp 'build/install/link-practice/lib/*' com.example.link.net.AsyncTransferServer
 * 환경 변수: MOCK_PORT(기본 9300)
 */
// 요청을 받는 대로 동시에 처리하고, 처리가 끝난 순서대로 응답하는 모의 대외 기관 서버.
public class AsyncTransferServer {

    static final RecordMapper<TransferRequest> REQUEST =
            new RecordMapper<>(Messages.TRANSFER_REQUEST, TransferRequest.class);
    static final RecordMapper<TransferResponse> RESPONSE =
            new RecordMapper<>(Messages.TRANSFER_RESPONSE, TransferResponse.class);
    static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("MOCK_PORT", "9300"));
        try (ServerSocket server = new ServerSocket(port);
                ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            log("listening on port " + port);
            while (true) {
                Socket socket = server.accept();
                pool.submit(() -> serve(socket));
            }
        }
    }

    // 거래마다 처리 시간을 다르게 둔다. 7번 거래는 2.5초가 걸린다.
    static long delayMs(long transactionNo) {
        // 7번을 뺀 거래는 번호에 따라 100~500ms 가 걸린다. 7번은 클라이언트의 기본 응답 대기 시간(2초)을 넘긴다.
        return transactionNo == 7 ? 2500 : (transactionNo * 37 % 5 + 1) * 100;
    }

    static void serve(Socket socket) {
        Object writeLock = new Object();
        try (socket; InputStream in = socket.getInputStream(); OutputStream out = socket.getOutputStream();
                ExecutorService workers = Executors.newVirtualThreadPerTaskExecutor()) {
            byte[] message;
            while ((message = FrameCodec.read(in)) != null) {
                TransferRequest req = REQUEST.fromMessage(message);
                long delay = delayMs(req.transactionNo());
                log("recv no=" + req.transactionNo() + " (처리 " + delay + " ms)");
                // 처리를 가상 스레드에 맡기고 읽는 반복문은 바로 다음 요청을 읽는다.
                workers.submit(() -> {
                    Thread.sleep(delay);
                    TransferResponse res = new TransferResponse("0210", req.workCode(), req.transactionNo(),
                            LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS), "0000", "",
                            req.toAccount(), req.amount(), req.receiverName(),
                            LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS), "");
                    // 여러 스레드가 같은 연결에 쓰므로, 전문 하나를 다 쓸 때까지 다른 스레드는 기다린다.
                    synchronized (writeLock) {
                        FrameCodec.write(out, RESPONSE.toMessage(res));
                    }
                    log("sent no=" + res.transactionNo());
                    return null;
                });
            }
        } catch (Exception e) {
            log("error " + e);
        }
    }

    static void log(String text) {
        System.out.println(LocalTime.now().format(TIME) + " [mock] " + text);
    }
}
