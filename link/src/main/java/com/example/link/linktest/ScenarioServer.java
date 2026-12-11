package com.example.link.linktest;

import com.example.link.message.Messages;
import com.example.link.message.RecordMapper;
import com.example.link.message.TransferRequest;
import com.example.link.message.TransferResponse;
import com.example.link.net.FrameCodec;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 9편 "모의 서버"에서 만든다. 시나리오 파일은 한 줄에 거래 고유번호, 동작, 값, 기대 결과를 공백으로 구분해 적는다.
 * 서버는 앞의 세 칸만 읽고, 기대 결과는 LinkTest 가 읽는다. 시나리오에 없는 번호에는 정상으로 응답한다.
 * 동작: OK, CODE(응답 코드 지정), DELAY(ms 만큼 늦게 응답), DROP(응답하지 않음), CLOSE(연결 닫기),
 *       BAD_FIELD(숫자 필드에 문자), BAD_LENGTH(길이 헤더와 실제 길이가 다름)
 *
 * 실행: ./gradlew -q installDist 로 빌드한 뒤
 *   java -cp 'build/install/link-practice/lib/*' com.example.link.linktest.ScenarioServer [시나리오 파일]
 * 시나리오 파일의 기본값은 scenarios/link-test.txt 다. 실습 폴더(link-practice)에서 실행한다.
 * 환경 변수: MOCK_PORT(기본 9600)
 */
// 9편 실습: 시나리오 파일에 적힌 대로 응답하는 모의 대외 기관 서버.
public class ScenarioServer {

    static final RecordMapper<TransferRequest> REQUEST =
            new RecordMapper<>(Messages.TRANSFER_REQUEST, TransferRequest.class);
    static final RecordMapper<TransferResponse> RESPONSE =
            new RecordMapper<>(Messages.TRANSFER_RESPONSE, TransferResponse.class);

    record Action(String kind, String value) {
    }

    static final Map<Long, Action> SCENARIOS = new HashMap<>();
    static MessageLog log;

    public static void main(String[] args) throws Exception {
        Path scenarioFile = Path.of(args.length > 0 ? args[0] : "scenarios/link-test.txt");
        for (String line : Files.readAllLines(scenarioFile, StandardCharsets.UTF_8)) {
            String[] t = line.strip().split("\\s+");
            // 빈 줄과 # 으로 시작하는 줄은 건너뛴다.
            if (t[0].isEmpty() || t[0].startsWith("#")) {
                continue;
            }
            SCENARIOS.put(Long.parseLong(t[0]), new Action(t[1], t.length > 2 ? t[2] : "-"));
        }
        log = new MessageLog(Path.of("work/link-test/server.log"));
        int port = Integer.parseInt(System.getenv().getOrDefault("MOCK_PORT", "9600"));
        try (ServerSocket server = new ServerSocket(port);
                ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            System.out.println("listening on port " + port + ", 시나리오 " + SCENARIOS.size() + "건");
            while (true) {
                Socket socket = server.accept();
                pool.submit(() -> serve(socket));
            }
        }
    }

    static void serve(Socket socket) {
        try (socket; InputStream in = socket.getInputStream(); OutputStream out = socket.getOutputStream()) {
            byte[] message;
            while ((message = FrameCodec.read(in)) != null) {
                log.write("RECV", Messages.TRANSFER_REQUEST, message, "");
                TransferRequest req = REQUEST.fromMessage(message);
                Action action = SCENARIOS.getOrDefault(req.transactionNo(), new Action("OK", "-"));
                if (!respond(req, action, out)) {
                    return;
                }
            }
        } catch (Exception e) {
            log.note("error " + e);
        }
    }

    // 시나리오의 동작대로 응답한다. 연결을 닫아야 하면 false 를 돌려준다.
    static boolean respond(TransferRequest req, Action action, OutputStream out) throws Exception {
        long no = req.transactionNo();
        switch (action.kind()) {
            case "OK" -> send(out, response(req, "0000"), "");
            case "CODE" -> send(out, response(req, action.value()), "");
            case "DELAY" -> {
                Thread.sleep(Long.parseLong(action.value()));
                send(out, response(req, "0000"), "delay=" + action.value() + "ms");
            }
            // 응답하지 않고 연결은 둔다. 클라이언트는 응답 대기 시간을 넘겨 타임아웃이 난다.
            case "DROP" -> log.note("no=" + no + " 응답하지 않음(DROP)");
            case "CLOSE" -> {
                log.note("no=" + no + " 응답 없이 연결 닫음(CLOSE)");
                return false;
            }
            case "BAD_FIELD" -> {
                // 이체 금액 필드(헤더 40바이트 + 입금 계좌번호 16바이트 뒤)의 한 자리를 문자 O 로 바꾼다.
                byte[] m = RESPONSE.toMessage(response(req, "0000"));
                // 숫자 0 과 모양이 비슷한 영문자 O 다. 받는 쪽은 숫자 필드 검사에서 형식 오류를 낸다.
                m[40 + 16 + 7] = 'O';
                send(out, m, "");
            }
            case "BAD_LENGTH" -> {
                // 길이 헤더에는 실제보다 10바이트 긴 값을 적는다.
                byte[] m = RESPONSE.toMessage(response(req, "0000"));
                // 받는 쪽은 오지 않는 10바이트를 기다리다 응답 대기 시간을 넘긴다. FrameCodec.write 를 쓰지 않고 헤더를 직접 쓴다.
                String header = String.format("%04d", m.length + 10);
                out.write(header.getBytes(StandardCharsets.US_ASCII));
                out.write(m);
                out.flush();
                log.write("SEND", Messages.TRANSFER_RESPONSE, m, "길이 헤더=" + header + " (실제 " + m.length + "바이트)");
            }
            default -> throw new IllegalArgumentException("알 수 없는 동작: " + action.kind());
        }
        return true;
    }

    static TransferResponse response(TransferRequest req, String code) {
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        return new TransferResponse("0210", req.workCode(), req.transactionNo(), now, code, "",
                req.toAccount(), req.amount(), req.receiverName(), now, "");
    }

    static void send(OutputStream out, TransferResponse res, String note) throws IOException {
        send(out, RESPONSE.toMessage(res), note);
    }

    static void send(OutputStream out, byte[] m, String note) throws IOException {
        FrameCodec.write(out, m);
        log.write("SEND", Messages.TRANSFER_RESPONSE, m, note);
    }
}
