package com.example.link.net;

import com.example.link.message.Messages;
import com.example.link.message.RecordMapper;
import com.example.link.message.TransferResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;

/**
 * 7편 "연결 클래스"에서 만든다. InterbankTransfer 가 이 클래스로 이체 요청과 결과 조회를 보낸다.
 * 연결을 맺으면서 받는 스레드를 시작하고, 응답은 거래 고유번호로 짝을 찾아 call 을 부른 쪽에 돌려준다.
 */
// 대외 기관과 맺은 연결 하나. 6편의 FailureClient 에서 보내고 받는 부분만 분리한 클래스다.
public class LinkChannel implements AutoCloseable {

    static final RecordMapper<TransferResponse> RESPONSE =
            new RecordMapper<>(Messages.TRANSFER_RESPONSE, TransferResponse.class);

    private final Socket socket = new Socket();
    // 응답을 기다리는 거래 목록
    private final Map<Long, CompletableFuture<TransferResponse>> pending = new ConcurrentHashMap<>();
    private final int timeoutMs;
    private final Consumer<String> log;
    private OutputStream out;

    public LinkChannel(String host, int port, int timeoutMs, Consumer<String> log) throws IOException {
        this.timeoutMs = timeoutMs;
        this.log = log;
        socket.connect(new InetSocketAddress(host, port), timeoutMs);
        out = socket.getOutputStream();
        Thread.ofVirtual().start(this::receive);
    }

    // 전문을 보내고 응답 대기 시간까지 기다린다. 응답이 없으면 null 을 돌려준다.
    public TransferResponse call(long no, byte[] message) throws IOException, InterruptedException {
        CompletableFuture<TransferResponse> future = new CompletableFuture<>();
        // 전문을 쓰기 전에 목록에 먼저 넣는다. 응답이 먼저 와도 짝을 찾을 수 있다.
        pending.put(no, future);
        // 길이 헤더와 전문이 다른 스레드의 쓰기와 섞이지 않게 한다.
        synchronized (out) {
            FrameCodec.write(out, message);
        }
        try {
            return future.get(timeoutMs, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            // 응답 대기 시간을 넘긴 거래는 목록에서 지운다. 그 뒤에 온 응답은 짝이 없는 응답이 된다.
            pending.remove(no);
            return null;
        } catch (java.util.concurrent.ExecutionException e) {
            throw new IOException(e.getCause());
        }
    }

    // 받는 스레드가 실행하는 메서드. 연결이 닫힐 때까지 응답을 읽는다.
    private void receive() {
        try {
            InputStream in = socket.getInputStream();
            byte[] message;
            while ((message = FrameCodec.read(in)) != null) {
                TransferResponse res = RESPONSE.fromMessage(message);
                CompletableFuture<TransferResponse> f = pending.remove(res.transactionNo());
                if (f == null) {
                    // 대기 시간이 지난 뒤에 온 응답으로는 거래 상태를 바꾸지 않는다. 결과는 결과 조회로 확정한다.
                    log.accept("짝이 없는 응답 no=" + res.transactionNo() + " type=" + res.messageType()
                            + " 응답 코드 " + res.responseCode() + " (상태는 바꾸지 않음)");
                } else {
                    f.complete(res);
                }
            }
        } catch (IOException e) {
            if (!socket.isClosed()) {
                log.accept("받는 스레드 오류: " + e);
            }
        }
    }

    @Override
    public void close() throws IOException {
        socket.close();
    }
}
