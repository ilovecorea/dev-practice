package com.example.link.linktest;

import com.example.link.message.FieldSpec;
import com.example.link.message.Layout;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

/**
 * 9편 "전문 로그"에서 만든다. ScenarioServer 는 work/link-test/server.log 에, LinkTest 는 work/link-test/client.log 에 남긴다.
 * 오류가 났을 때 양쪽 로그의 같은 거래를 나란히 놓고, 어느 쪽이 무엇을 보냈는지 바이트 단위로 확인하려고 쓴다.
 */
// 전문 로그: 주고받은 전문을 필드로 나누지 않고 원래 모양대로 한 줄씩 남긴다. 계좌번호와 이름은 가려서 남긴다.
public final class MessageLog {

    static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
    private final Path file;

    public MessageLog(Path file) throws IOException {
        Files.createDirectories(file.getParent());
        this.file = file;
    }

    // direction: SEND 또는 RECV. note: 전문 밖의 사정(길이 헤더 값, 오류 등)
    // len 은 길이 헤더를 뺀 전문의 바이트 수다. 전문은 앞뒤를 | 로 감싸 뒤쪽 공백까지 보이게 한다.
    public synchronized void write(String direction, Layout layout, byte[] message, String note) {
        String line = LocalTime.now().format(TIME) + " " + direction
                + " len=" + message.length + " |" + mask(layout, message) + "|"
                + (note.isEmpty() ? "" : " " + note) + "\n";
        try {
            Files.writeString(file, line, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        // 로그를 쓰지 못해도 거래 처리는 멈추지 않는다.
        } catch (IOException e) {
            System.err.println("전문 로그를 쓰지 못했습니다: " + e);
        }
    }

    // 전문이 아닌 사건(타임아웃, 연결 끊김, 형식 오류)을 한 줄로 남긴다.
    public synchronized void note(String text) {
        try {
            Files.writeString(file, LocalTime.now().format(TIME) + " NOTE " + text + "\n", StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("전문 로그를 쓰지 못했습니다: " + e);
        }
    }

    // 레이아웃의 필드 위치대로 잘라 읽고, 계좌번호는 앞 4자리와 뒤 4자리만, 이름은 첫 글자만 남긴다.
    static String mask(Layout layout, byte[] message) {
        Charset cs = Charset.forName("EUC-KR");
        StringBuilder sb = new StringBuilder();
        int offset = 0;
        for (FieldSpec f : layout.fields()) {
            if (offset >= message.length) {
                break;
            }
            // 형식 오류가 난 전문도 남겨야 하므로, 레이아웃보다 짧은 전문은 있는 데까지만 읽는다.
            int end = Math.min(offset + f.length(), message.length);
            String value = new String(Arrays.copyOfRange(message, offset, end), cs);
            // 필드 이름으로 가릴 필드를 고른다. fromAccount, toAccount 는 계좌번호, receiverName 은 이름이다.
            if (f.name().endsWith("Account")) {
                value = maskMiddle(value, 4, 4);
            } else if (f.name().endsWith("Name")) {
                value = maskMiddle(value, 1, 0);
            }
            sb.append(value);
            offset = end;
        }
        // 레이아웃보다 긴 전문은 남는 바이트를 그대로 붙인다.
        if (offset < message.length) {
            sb.append(new String(message, offset, message.length - offset, cs));
        }
        return sb.toString();
    }

    // 앞 head 글자와 뒤 tail 글자만 남기고 가운데를 * 로 바꾼다. 뒤쪽 공백은 그대로 붙여 필드의 글자 수를 유지한다.
    static String maskMiddle(String value, int head, int tail) {
        String v = value.stripTrailing();
        if (v.length() <= head + tail) {
            return value;
        }
        return v.substring(0, head) + "*".repeat(v.length() - head - tail) + v.substring(v.length() - tail)
                + value.substring(v.length());
    }
}
