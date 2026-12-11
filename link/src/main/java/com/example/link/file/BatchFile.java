package com.example.link.file;

import com.example.link.message.Layout;
import com.example.link.message.MessageFormatException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 8편 "파일 검증"에서 만든다. DailyReconcile 이 받은 파일을 이 클래스로 읽는다.
 * 검증은 다섯 단계이고, 하나라도 어긋나면 예외를 던지고 파일 내용을 돌려주지 않는다.
 */
// 일괄 파일을 읽고 검증한다. 검증에 실패하면 MessageFormatException 을 던진다.
public final class BatchFile {

    // 검증을 통과한 파일의 내용. 레코드마다 필드 이름과 값의 Map 이다.
    public record Contents(Map<String, Object> header, List<Map<String, Object>> data, Map<String, Object> trailer) {
    }

    private BatchFile() {
    }

    public static Contents read(Path file, long expectedDate) throws IOException {
        byte[] bytes = Files.readAllBytes(file);
        // 1) 파일 크기: 줄 길이(101바이트)의 배수여야 한다.
        // 전송이 레코드 중간에서 끊긴 파일은 여기서 걸린다.
        if (bytes.length % FileLayouts.LINE_LENGTH != 0) {
            throw new MessageFormatException("파일 크기 " + bytes.length + "바이트가 줄 길이 "
                    + FileLayouts.LINE_LENGTH + "바이트의 배수가 아닙니다");
        }
        int lines = bytes.length / FileLayouts.LINE_LENGTH;
        if (lines < 2) {
            throw new MessageFormatException("헤더와 트레일러가 모두 있어야 하는데 줄 수가 " + lines + "입니다");
        }
        List<byte[]> records = new ArrayList<>();
        for (int i = 0; i < lines; i++) {
            int from = i * FileLayouts.LINE_LENGTH;
            // 줄마다 101번째 바이트가 줄바꿈인지 본다. 레코드 길이가 어긋난 줄을 찾는다.
            if (bytes[from + FileLayouts.RECORD_LENGTH] != '\n') {
                throw new MessageFormatException((i + 1) + "번째 줄 끝에 줄바꿈이 없습니다");
            }
            records.add(Arrays.copyOfRange(bytes, from, from + FileLayouts.RECORD_LENGTH));
        }
        // 2) 레코드 구분: 첫 줄은 H, 마지막 줄은 T, 나머지는 D 여야 한다.
        Map<String, Object> header = decode(FileLayouts.HEADER, records.getFirst(), "H", 1);
        // 전송이 레코드 경계에서 끊긴 파일은 크기가 맞아도 마지막 줄이 T 가 아니라서 여기서 걸린다.
        Map<String, Object> trailer = decode(FileLayouts.TRAILER, records.getLast(), "T", lines);
        List<Map<String, Object>> data = new ArrayList<>();
        long total = 0;
        for (int i = 1; i < lines - 1; i++) {
            Map<String, Object> d = decode(FileLayouts.DATA, records.get(i), "D", i + 1);
            // 3) 일련번호: 1부터 빠짐없이 이어져야 한다.
            if ((long) d.get("seq") != i) {
                throw new MessageFormatException((i + 1) + "번째 줄의 일련번호가 다릅니다: 기대 " + i + ", 실제 " + d.get("seq"));
            }
            total += (long) d.get("amount");
            data.add(d);
        }
        // 4) 업무 기준일: 받기로 한 날짜의 파일이어야 한다.
        if ((long) header.get("businessDate") != expectedDate) {
            throw new MessageFormatException("업무 기준일이 다릅니다: 기대 " + expectedDate + ", 실제 " + header.get("businessDate"));
        }
        // 5) 건수와 금액 합계: 트레일러의 값과 데이터 레코드를 센 값이 같아야 한다.
        if ((long) trailer.get("recordCount") != data.size()) {
            throw new MessageFormatException("건수가 다릅니다: 트레일러 " + trailer.get("recordCount") + ", 데이터 레코드 " + data.size());
        }
        // 건수가 같아도 금액이 바뀐 파일은 합계에서 걸린다.
        if ((long) trailer.get("totalAmount") != total) {
            throw new MessageFormatException("금액 합계가 다릅니다: 트레일러 " + trailer.get("totalAmount") + ", 데이터 레코드 " + total);
        }
        return new Contents(header, data, trailer);
    }

    private static Map<String, Object> decode(Layout layout, byte[] record, String type, int line) {
        String actual = new String(record, 0, 1, StandardCharsets.US_ASCII);
        if (!actual.equals(type)) {
            throw new MessageFormatException(line + "번째 줄의 레코드 구분이 다릅니다: 기대 " + type + ", 실제 " + actual);
        }
        return layout.decode(record);
    }
}
