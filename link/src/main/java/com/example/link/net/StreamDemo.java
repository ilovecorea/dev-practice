package com.example.link.net;

import com.example.link.message.MessageFormatException;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * 4편 "TCP와 전문의 경계", "길이 헤더로 전문 구분하기"의 실습 프로그램이다.
 * 보내는 쪽과 받는 쪽을 한 프로그램 안에서 함께 실행하므로 서버를 따로 띄우지 않는다.
 *
 * 실행: ./gradlew -q installDist 로 빌드한 뒤
 *   java -cp 'build/install/link-practice/lib/*' com.example.link.net.StreamDemo 단계
 * 단계: naive(read 한 번으로 받기, 기본값), framed(길이 헤더로 받기),
 *       bad-header(숫자가 아닌 길이 헤더), cut(전문 도중 연결 끊김)
 */
// 4편 실습: TCP가 보낸 단위를 지키지 않는다는 것을 한 프로그램 안에서 확인한다.
public class StreamDemo {

    // 이체 요청 전문과 같은 140바이트를 한 글자로 채워, 어느 전문의 바이트인지 눈으로 구분한다.
    static final byte[] A = "A".repeat(140).getBytes(StandardCharsets.US_ASCII);
    static final byte[] B = "B".repeat(140).getBytes(StandardCharsets.US_ASCII);
    static final byte[] C = "C".repeat(140).getBytes(StandardCharsets.US_ASCII);

    public static void main(String[] args) throws Exception {
        String step = args.length > 0 ? args[0] : "naive";
        // 포트 0 은 비어 있는 포트를 운영체제가 골라 준다.
        try (ServerSocket server = new ServerSocket(0)) {
            Thread.ofVirtual().start(() -> send(server, step));
            try (Socket socket = new Socket("localhost", server.getLocalPort())) {
                InputStream in = socket.getInputStream();
                switch (step) {
                    case "naive" -> naive(in);
                    case "framed" -> framed(in);
                    case "bad-header", "cut" -> broken(in);
                    default -> System.out.println("사용법: naive | framed | bad-header | cut");
                }
            }
        }
    }

    // 보내는 쪽: 전문 A는 70바이트씩 두 번에 나눠 쓰고, 전문 B와 C는 한 번에 이어서 쓴다.
    static void send(ServerSocket server, String step) {
        try (Socket s = server.accept(); OutputStream out = s.getOutputStream()) {
            boolean framed = !step.equals("naive");
            if (step.equals("bad-header")) {
                // 길이 헤더에 숫자가 아닌 글자를 넣는다.
                out.write("01A0".getBytes(StandardCharsets.US_ASCII));
                return;
            }
            if (step.equals("cut")) {
                // 길이 헤더는 140바이트라고 적고, 100바이트만 보낸 뒤 연결을 닫는다.
                out.write("0140".getBytes(StandardCharsets.US_ASCII));
                out.write(A, 0, 100);
                return;
            }
            byte[] a = framed ? frame(A) : A;
            out.write(a, 0, a.length / 2);
            out.flush();
            // 앞 절반이 먼저 도착하게 잠깐 쉰다. 받는 쪽 read 는 전문의 절반만 받는다.
            Thread.sleep(200);
            out.write(a, a.length / 2, a.length - a.length / 2);
            out.flush();
            Thread.sleep(200);
            // B 와 C 를 write 한 번으로 보낸다. 받는 쪽 read 는 두 전문을 한꺼번에 받는다.
            ByteArrayOutputStream bc = new ByteArrayOutputStream();
            bc.writeBytes(framed ? frame(B) : B);
            bc.writeBytes(framed ? frame(C) : C);
            out.write(bc.toByteArray());
            out.flush();
        } catch (Exception e) {
            System.out.println("보내는 쪽 오류: " + e);
        }
    }

    // 전문 앞에 길이 헤더를 붙인 바이트를 만든다.
    static byte[] frame(byte[] message) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        FrameCodec.write(out, message);
        return out.toByteArray();
    }

    // 받는 쪽 1: read 한 번을 전문 하나로 여긴다.
    static void naive(InputStream in) throws Exception {
        byte[] buffer = new byte[1024];
        int n;
        int count = 0;
        while ((n = in.read(buffer)) != -1) {
            count++;
            System.out.println("read " + count + ": " + n + "바이트, 내용 " + summary(Arrays.copyOf(buffer, n)));
        }
    }

    // 받는 쪽 2: 길이 헤더를 읽고 그 길이만큼 다 받은 뒤 전문 하나로 여긴다.
    static void framed(InputStream in) throws Exception {
        byte[] message;
        int count = 0;
        while ((message = FrameCodec.read(in)) != null) {
            count++;
            System.out.println("전문 " + count + ": " + message.length + "바이트, 내용 " + summary(message));
        }
        System.out.println("상대가 연결을 닫았습니다");
    }

    // 길이 헤더가 잘못됐거나 전문 도중에 끊겼을 때 FrameCodec.read 가 던지는 예외를 출력한다.
    static void broken(InputStream in) throws Exception {
        try {
            FrameCodec.read(in);
        } catch (MessageFormatException | java.io.EOFException e) {
            System.out.println(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    // 같은 글자가 이어진 구간을 "A×70" 꼴로 줄여 보여 준다.
    static String summary(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < bytes.length) {
            int j = i;
            while (j < bytes.length && bytes[j] == bytes[i]) {
                j++;
            }
            if (j - i > 3) {
                sb.append((char) bytes[i]).append('×').append(j - i).append(' ');
            } else {
                sb.append(new String(bytes, i, j - i, StandardCharsets.US_ASCII)).append(' ');
            }
            i = j;
        }
        return sb.toString().trim();
    }
}
