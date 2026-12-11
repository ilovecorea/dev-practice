package com.example.link.net;

import com.example.link.message.Messages;
import com.example.link.message.RecordMapper;
import com.example.link.message.TransferRequest;
import com.example.link.message.TransferResponse;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * 4편 "모의 서버와 이체 전문 주고받기"의 클라이언트다. TransferServer 를 먼저 실행해 둔다.
 *
 * 실행: ./gradlew -q installDist 로 빌드한 뒤
 *   java -cp 'build/install/link-practice/lib/*' com.example.link.net.TransferClient
 * 환경 변수: MOCK_HOST(기본 localhost), MOCK_PORT(기본 9200), TIMEOUT_MS(기본 3000)
 */
// 이체 요청 전문 세 건을 연결 하나로 보내고 응답을 받는다.
public class TransferClient {

    static final RecordMapper<TransferRequest> REQUEST =
            new RecordMapper<>(Messages.TRANSFER_REQUEST, TransferRequest.class);
    static final RecordMapper<TransferResponse> RESPONSE =
            new RecordMapper<>(Messages.TRANSFER_RESPONSE, TransferResponse.class);

    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("MOCK_HOST", "localhost");
        int port = Integer.parseInt(System.getenv().getOrDefault("MOCK_PORT", "9200"));
        int timeoutMs = Integer.parseInt(System.getenv().getOrDefault("TIMEOUT_MS", "3000"));
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), timeoutMs);
            // 응답 대기 시간이다. 읽기 한 번이 이 시간을 넘으면 SocketTimeoutException 이 난다.
            socket.setSoTimeout(timeoutMs);
            OutputStream out = socket.getOutputStream();
            InputStream in = socket.getInputStream();
            long[] amounts = {50_000, 120_000, 7_000};
            for (int i = 0; i < amounts.length; i++) {
                // 거래 고유번호는 1, 2, 3 이다. 요청의 응답 코드와 예비 필드는 빈 값으로 보낸다.
                TransferRequest req = new TransferRequest("0200", "TRF1", i + 1,
                        LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS), "", "",
                        "1002003004005", 999, "3333012345678", amounts[i], "홍길동", "12월 회비", "");
                long start = System.nanoTime();
                FrameCodec.write(out, REQUEST.toMessage(req));
                byte[] message = FrameCodec.read(in);
                TransferResponse res = RESPONSE.fromMessage(message);
                long ms = (System.nanoTime() - start) / 1_000_000;
                // 연결에 실제로 쓴 바이트 수를 보이려고 전문 길이에 길이 헤더 4바이트를 더한다.
                System.out.printf("no=%d 요청 %d바이트 -> 응답 %d바이트, 응답 코드 %s, 금액 %d, 받는 분 %s (%d ms)%n",
                        res.transactionNo(), REQUEST.toMessage(req).length + FrameCodec.HEADER_LENGTH,
                        message.length + FrameCodec.HEADER_LENGTH, res.responseCode(), res.amount(), res.receiverName(), ms);
            }
        }
    }
}
