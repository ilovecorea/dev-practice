package com.example.link.message;

import java.time.LocalDateTime;
import java.util.Arrays;

/**
 * 3편 "레이아웃 표 출력", "전문 만들고 다시 읽기", "변환 오류 확인"의 실습 프로그램이다.
 *
 * 실행: ./gradlew -q installDist 로 빌드한 뒤
 *   java -cp 'build/install/link-practice/lib/*' com.example.link.message.ParseDemo 단계
 * 단계: describe(레이아웃 표), roundtrip(전문을 만들고 다시 읽기, 기본값), errors(오류 여섯 가지)
 */
// 3편 실습: 레이아웃 정의로 전문을 만들고 파싱한다.
public class ParseDemo {

    static final RecordMapper<TransferRequest> MAPPER =
            new RecordMapper<>(Messages.TRANSFER_REQUEST, TransferRequest.class);

    public static void main(String[] args) {
        String step = args.length > 0 ? args[0] : "roundtrip";
        switch (step) {
            case "describe" -> System.out.print(Messages.TRANSFER_REQUEST.describe());
            case "roundtrip" -> roundtrip();
            case "errors" -> errors();
            default -> System.out.println("사용법: describe | roundtrip | errors");
        }
    }

    static TransferRequest sample() {
        return new TransferRequest("0200", "TRF1", 1, LocalDateTime.of(2026, 12, 9, 15, 30, 0), "", "",
                "1002003004005", 999, "3333012345678", 50_000, "홍길동", "12월 회비", "");
    }

    // 객체를 전문으로 만들고 그 전문을 다시 객체로 읽어, 값이 처음과 같은지 확인한다.
    static void roundtrip() {
        TransferRequest sent = sample();
        byte[] message = MAPPER.toMessage(sent);
        System.out.println("보낸 객체: " + sent);
        System.out.println("전문     : [" + new String(message, Fields.EUC_KR) + "] " + message.length + "바이트");
        TransferRequest received = MAPPER.fromMessage(message);
        System.out.println("받은 객체: " + received);
        System.out.println("같은 값  : " + sent.equals(received));
    }

    // 전문과 레이아웃이 어긋나는 경우 여섯 가지를 차례로 만들어 오류 메시지를 확인한다.
    static void errors() {
        byte[] message = MAPPER.toMessage(sample());
        try {
            // 오류 1: 140바이트 전문에서 마지막 1바이트가 빠졌다.
            MAPPER.fromMessage(Arrays.copyOf(message, 139));
        } catch (MessageFormatException e) {
            System.out.println("오류 1: " + e.getMessage());
        }
        byte[] broken = message.clone();
        // 오류 2: 이체 금액 필드(76~88번째 바이트) 가운데 한 자리를 공백으로 바꿨다.
        broken[80] = ' ';
        try {
            MAPPER.fromMessage(broken);
        } catch (MessageFormatException e) {
            System.out.println("오류 2: " + e.getMessage());
        }
        byte[] badDate = message.clone();
        // 오류 3: 전송 일시의 월 자리를 13 으로 바꿨다. 숫자이지만 날짜가 아니다.
        badDate[22] = '1';
        badDate[23] = '3';
        try {
            MAPPER.fromMessage(badDate);
        } catch (MessageFormatException e) {
            System.out.println("오류 3: " + e.getMessage());
        }
        byte[] utf8Name = message.clone();
        // 오류 4: 받는 분 이름 필드(89~108번째 바이트)만 UTF-8 로 채웠다. 받는 쪽은 EUC-KR 로 읽는다.
        System.arraycopy(Fields.text("홍길동", 20, java.nio.charset.StandardCharsets.UTF_8), 0, utf8Name, 88, 20);
        try {
            MAPPER.fromMessage(utf8Name);
        } catch (MessageFormatException e) {
            System.out.println("오류 4: " + e.getMessage());
        }
        try {
            // 오류 5: 받는 분 이름이 EUC-KR 로 20바이트를 넘는다. 보내기 전에 오류가 난다.
            MAPPER.toMessage(new TransferRequest("0200", "TRF1", 1, LocalDateTime.of(2026, 12, 9, 15, 30, 0), "", "",
                    "1002003004005", 999, "3333012345678", 50_000, "주식회사한국전자결제서비스", "", ""));
        } catch (FieldFormatException e) {
            System.out.println("오류 5: " + e.getMessage());
        }
        try {
            // 오류 6: record 의 구성 요소가 레이아웃의 필드와 다르다.
            new RecordMapper<>(Messages.TRANSFER_REQUEST, OldTransferRequest.class);
        } catch (IllegalArgumentException e) {
            System.out.println("오류 6: " + e.getMessage());
        }
    }

    // 데이터 예비 필드를 빠뜨린 record
    record OldTransferRequest(String messageType, String workCode, long transactionNo, LocalDateTime sentAt,
            String responseCode, String headerReserved, String fromAccount, int bankCode, String toAccount,
            long amount, String receiverName, String memo) {
    }
}
