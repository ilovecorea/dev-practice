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
 * 4편 "모의 서버와 이체 전문 주고받기"의 모의 대외 기관 서버다.
 * 요청 하나를 처리해 응답한 뒤에 다음 요청을 읽는다. 5편의 AsyncTransferServer 와 비교하는 기준이다.
 *
 * 실행: ./gradlew -q installDist 로 빌드한 뒤
 *   java -cp 'build/install/link-practice/lib/*' com.example.link.net.TransferServer
 * 환경 변수: MOCK_PORT(기본 9200)
 */
// 이체 전문을 받는 모의 대외 기관 서버. 연결 하나에서 전문을 여러 건 주고받는다.
public class TransferServer {

    static final RecordMapper<TransferRequest> REQUEST =
            new RecordMapper<>(Messages.TRANSFER_REQUEST, TransferRequest.class);
    static final RecordMapper<TransferResponse> RESPONSE =
            new RecordMapper<>(Messages.TRANSFER_RESPONSE, TransferResponse.class);
    static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("MOCK_PORT", "9200"));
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
        String peer = socket.getRemoteSocketAddress().toString();
        log("connected " + peer);
        try (socket; InputStream in = socket.getInputStream(); OutputStream out = socket.getOutputStream()) {
            byte[] message;
            // null 이면 상대가 연결을 닫은 것이므로 반복을 끝낸다.
            while ((message = FrameCodec.read(in)) != null) {
                TransferRequest req = REQUEST.fromMessage(message);
                log("recv no=" + req.transactionNo() + " amount=" + req.amount() + " to=" + req.toAccount());
                // 응답은 요청의 거래 고유번호, 입금 계좌번호, 금액, 이름을 그대로 돌려준다. 0000 은 정상 처리다.
                // 전문의 일시 필드는 초까지만 담으므로 초 아래를 버린다.
                TransferResponse res = new TransferResponse("0210", req.workCode(), req.transactionNo(),
                        LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS), "0000", "",
                        req.toAccount(), req.amount(), req.receiverName(),
                        LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS), "");
                FrameCodec.write(out, RESPONSE.toMessage(res));
                log("sent no=" + res.transactionNo() + " code=" + res.responseCode());
            }
            log("closed " + peer);
        } catch (Exception e) {
            log("error " + peer + " " + e);
        }
    }

    static void log(String text) {
        System.out.println(LocalTime.now().format(TIME) + " [mock] " + text);
    }
}
