package com.example.link.net;

import com.example.link.message.MessageFormatException;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * 4편 "길이 헤더로 전문 구분하기"에서 만든다. 5편부터 9편까지 모든 서버와 클라이언트가 이 클래스로 전문을 주고받는다.
 * TCP 는 보낸 단위를 지키지 않으므로 read 한 번이 전문 하나가 아니다.
 * 그래서 전문 앞에 길이를 적어 보내고, 받는 쪽은 그 길이만큼 다 받은 뒤에 전문 하나로 여긴다.
 */
// 전문 앞에 4바이트 길이 헤더(ASCII 숫자, 헤더 자신의 길이는 빼고 센다)를 붙여 주고받는다.
public final class FrameCodec {

    public static final int HEADER_LENGTH = 4;
    // 주고받을 수 있는 가장 긴 전문 길이. 대외 기관과 같은 값으로 맞춘다. 4096 은 실습에서 정한 값이다.
    public static final int MAX_LENGTH = 4096;

    private FrameCodec() {
    }

    // 길이 헤더와 전문을 이어서 쓴다. 한 연결에 여러 스레드가 쓸 때는 부르는 쪽에서 이 호출 전체를 잠가야 한다.
    public static void write(OutputStream out, byte[] message) throws IOException {
        if (message.length > MAX_LENGTH) {
            throw new IllegalArgumentException("전문 길이 " + message.length + "바이트가 최대 길이 " + MAX_LENGTH + "바이트를 넘습니다");
        }
        // 140바이트 전문이면 헤더는 "0140" 이다.
        String header = String.format("%04d", message.length);
        out.write(header.getBytes(StandardCharsets.US_ASCII));
        out.write(message);
        out.flush();
    }

    // 전문 하나를 끝까지 읽는다. 상대가 전문 사이에서 연결을 닫았으면 null 을 돌려준다.
    public static byte[] read(InputStream in) throws IOException {
        // readNBytes 는 요청한 바이트를 다 받거나 스트림이 끝날 때까지 기다린다.
        // 스트림이 먼저 끝나면 받은 만큼만 돌려주므로, 돌려받은 길이를 요청한 길이와 비교한다.
        byte[] header = in.readNBytes(HEADER_LENGTH);
        // 0바이트면 전문과 전문 사이에서 닫은 정상 종료다. 1~3바이트면 헤더 도중에 끊긴 것이다.
        if (header.length == 0) {
            return null;
        }
        if (header.length < HEADER_LENGTH) {
            throw new EOFException("길이 헤더를 " + header.length + "바이트만 받고 연결이 끊겼습니다");
        }
        String digits = new String(header, StandardCharsets.US_ASCII);
        if (!digits.chars().allMatch(c -> c >= '0' && c <= '9')) {
            throw new MessageFormatException("길이 헤더가 숫자가 아닙니다: [" + digits + "]");
        }
        int length = Integer.parseInt(digits);
        // 길이 헤더를 잘못 읽으면 다음 전문이 어디서 시작하는지 알 수 없다. 이 연결에서 받은 바이트는 더 해석하지 않는다.
        if (length == 0 || length > MAX_LENGTH) {
            throw new MessageFormatException("길이 헤더 값 " + length + "이(가) 허용 범위 1~" + MAX_LENGTH + "를 벗어납니다");
        }
        byte[] body = in.readNBytes(length);
        if (body.length < length) {
            throw new EOFException("전문 " + length + "바이트 가운데 " + body.length + "바이트만 받고 연결이 끊겼습니다");
        }
        return body;
    }
}
