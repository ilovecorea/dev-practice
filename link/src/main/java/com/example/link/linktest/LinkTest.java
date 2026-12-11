package com.example.link.linktest;

import com.example.link.message.MessageFormatException;
import com.example.link.message.Messages;
import com.example.link.message.RecordMapper;
import com.example.link.message.TransferRequest;
import com.example.link.message.TransferResponse;
import com.example.link.net.FrameCodec;
import java.io.EOFException;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;

/**
 * 9편 "테스트 실행기"에서 만든다. ScenarioServer 를 먼저 실행해 둔다.
 * 실패한 시나리오가 하나라도 있으면 종료 코드 1 로 끝나므로, 빌드 서버에서 성공과 실패를 가릴 수 있다.
 * 주고받은 전문은 work/link-test/client.log 에 남긴다.
 *
 * 실행: ./gradlew -q installDist 로 빌드한 뒤
 *   java -cp 'build/install/link-practice/lib/*' com.example.link.linktest.LinkTest [시나리오 파일]
 * 시나리오 파일의 기본값은 scenarios/link-test.txt 다. 실습 폴더(link-practice)에서 실행한다.
 * 환경 변수: MOCK_HOST(기본 localhost), MOCK_PORT(기본 9600), TIMEOUT_MS(기본 2000, 응답 대기 시간)
 */
// 9편 실습: 시나리오 파일의 거래를 하나씩 보내고, 결과가 기대 결과와 같은지 판정한다.
public class LinkTest {

    static final RecordMapper<TransferRequest> REQUEST =
            new RecordMapper<>(Messages.TRANSFER_REQUEST, TransferRequest.class);
    static final RecordMapper<TransferResponse> RESPONSE =
            new RecordMapper<>(Messages.TRANSFER_RESPONSE, TransferResponse.class);
    // 시나리오 파일의 기대 결과 낱말과 화면에 출력하는 이름. 응답 코드는 CODE_0101 처럼 적는다.
    static final Map<String, String> LABEL = Map.of(
            "NORMAL", "정상", "TIMEOUT", "타임아웃", "FORMAT_ERROR", "형식 오류", "CLOSED", "연결 끊김");

    public static void main(String[] args) throws Exception {
        Path scenarioFile = Path.of(args.length > 0 ? args[0] : "scenarios/link-test.txt");
        String host = System.getenv().getOrDefault("MOCK_HOST", "localhost");
        int port = Integer.parseInt(System.getenv().getOrDefault("MOCK_PORT", "9600"));
        int timeoutMs = Integer.parseInt(System.getenv().getOrDefault("TIMEOUT_MS", "2000"));
        MessageLog log = new MessageLog(Path.of("work/link-test/client.log"));
        System.out.println("응답 대기 시간 " + timeoutMs + "ms");
        System.out.println("거래번호  동작          기대            결과            판정");
        int failed = 0;
        int total = 0;
        for (String line : Files.readAllLines(scenarioFile, StandardCharsets.UTF_8)) {
            String[] t = line.strip().split("\\s+");
            if (t[0].isEmpty() || t[0].startsWith("#")) {
                continue;
            }
            long no = Long.parseLong(t[0]);
            // 값이 없는 동작은 시나리오 파일에 - 로 적혀 있다.
            String action = t[1] + (t[2].equals("-") ? "" : " " + t[2]);
            String expected = label(t[3]);
            String actual = run(host, port, timeoutMs, no, log);
            boolean pass = expected.equals(actual);
            total++;
            if (!pass) {
                failed++;
            }
            System.out.println(pad(Long.toString(no), 10) + pad(action, 14) + pad(expected, 16) + pad(actual, 16)
                    + (pass ? "PASS" : "FAIL"));
        }
        System.out.println("전체 " + total + "건, 실패 " + failed + "건");
        System.exit(failed == 0 ? 0 : 1);
    }

    // 거래 하나를 새 연결로 보내고 결과를 분류한다.
    static String run(String host, int port, int timeoutMs, long no, MessageLog log) throws IOException {
        TransferRequest req = new TransferRequest("0200", "TRF1", no, LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS),
                "", "", "1002003004005", 999, "3333012345678", 50_000, "홍길동", "", "");
        byte[] message = REQUEST.toMessage(req);
        // 시나리오마다 연결을 새로 맺는다. CLOSE 나 BAD_LENGTH 로 망가진 연결이 다음 시나리오에 영향을 주지 않는다.
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), timeoutMs);
            // 읽기 한 번을 기다리는 시간이다. 응답 전체를 받는 데 걸리는 시간의 한도가 아니다.
            socket.setSoTimeout(timeoutMs);
            FrameCodec.write(socket.getOutputStream(), message);
            log.write("SEND", Messages.TRANSFER_REQUEST, message, "");
            byte[] reply = FrameCodec.read(socket.getInputStream());
            if (reply == null) {
                log.note("no=" + no + " 응답 없이 연결이 닫힘");
                return "연결 끊김";
            }
            // 파싱하기 전에 로그부터 남긴다. 형식 오류가 난 전문도 로그에서 볼 수 있다.
            log.write("RECV", Messages.TRANSFER_RESPONSE, reply, "");
            TransferResponse res = RESPONSE.fromMessage(reply);
            return res.responseCode().equals("0000") ? "정상" : "응답 코드 " + res.responseCode();
        } catch (SocketTimeoutException e) {
            log.note("no=" + no + " 응답 대기 시간 " + timeoutMs + "ms 초과");
            return "타임아웃";
        } catch (MessageFormatException e) {
            log.note("no=" + no + " 형식 오류: " + e.getMessage());
            return "형식 오류";
        } catch (EOFException e) {
            log.note("no=" + no + " 연결 끊김: " + e.getMessage());
            return "연결 끊김";
        }
    }

    static String label(String code) {
        return code.startsWith("CODE_") ? "응답 코드 " + code.substring(5) : LABEL.get(code);
    }

    // 한글은 화면에서 두 칸을 차지하므로, 칸 수를 세어 공백으로 채운다.
    static String pad(String text, int width) {
        int cols = text.codePoints().map(c -> c >= 0xAC00 && c <= 0xD7A3 ? 2 : 1).sum();
        return text + " ".repeat(Math.max(1, width - cols));
    }
}
