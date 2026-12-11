package com.example.link.message;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.nio.charset.CharsetEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * 2편 "필드 채우기"와 "전문 조립과 문자 집합 확인"의 실습 프로그램이다.
 *
 * 실행: ./gradlew -q installDist 로 빌드한 뒤
 *   java -cp 'build/install/link-practice/lib/*' com.example.link.message.FixedLengthDemo 단계
 * 단계: numeric(숫자 필드), length(한글 바이트 길이), overflow(길이를 넘는 값),
 *       unmappable(EUC-KR 에 없는 글자), build(EUC-KR 전문 조립, 기본값), build-utf8(UTF-8 로 조립)
 */
// 2편 실습: 필드를 채우고 전문 한 건을 조립한다.
public class FixedLengthDemo {

    static final Charset EUC_KR = Fields.EUC_KR;
    static final Charset UTF_8 = StandardCharsets.UTF_8;

    public static void main(String[] args) {
        String step = args.length > 0 ? args[0] : "build";
        switch (step) {
            case "numeric" -> numeric();
            case "length" -> length();
            case "overflow" -> overflow();
            case "unmappable" -> unmappable();
            case "build" -> build(EUC_KR);
            case "build-utf8" -> build(UTF_8);
            default -> System.out.println("사용법: numeric | length | overflow | unmappable | build | build-utf8");
        }
    }

    // 숫자 필드를 0 으로 채운 결과와, 자릿수가 넘는 값에서 나는 오류를 확인한다.
    static void numeric() {
        show("이체 금액 50000, 9(13)", Fields.numeric(50_000, 13), EUC_KR);
        show("금리 3.25, 9(3)V9(4)", Fields.decimal(new BigDecimal("3.25"), 3, 4), EUC_KR);
        try {
            // 14자리 숫자를 13자리 필드에 넣는다.
            Fields.numeric(12_345_678_901_234L, 13);
        } catch (FieldFormatException e) {
            System.out.println("오류: " + e.getMessage());
        }
        try {
            // 소수 5자리를 소수 4자리 필드에 넣는다.
            Fields.decimal(new BigDecimal("3.12345"), 3, 4);
        } catch (FieldFormatException e) {
            System.out.println("오류: " + e.getMessage());
        }
    }

    // 같은 문자열의 글자 수와 EUC-KR, UTF-8 바이트 수를 비교한다.
    static void length() {
        for (String s : new String[] {"KIM", "홍길동", "홍길동 HONG"}) {
            System.out.printf("%-10s 글자 %2d, EUC-KR %2d바이트, UTF-8 %2d바이트%n",
                    s, s.length(), s.getBytes(EUC_KR).length, s.getBytes(UTF_8).length);
        }
        // String.format 은 글자 수로 20칸을 맞춘다. 한글 3글자면 EUC-KR 로 23바이트가 되어 필드 길이를 넘는다.
        String padded = String.format("%-20s", "홍길동");
        System.out.println("String.format 으로 20글자 채움: EUC-KR " + padded.getBytes(EUC_KR).length + "바이트");
        show("받는 분 이름 X(20), EUC-KR", Fields.text("홍길동", 20, EUC_KR), EUC_KR);
        show("받는 분 이름 X(20), UTF-8 ", Fields.text("홍길동", 20, UTF_8), UTF_8);
    }

    // 필드 길이를 넘는 값을 바이트 단위로 자를 때와 글자 단위로 자를 때를 비교한다.
    static void overflow() {
        String name = "주식회사한국전자결제서비스";
        System.out.println("값: " + name + " (EUC-KR " + name.getBytes(EUC_KR).length + "바이트)");
        try {
            Fields.text(name, 20, EUC_KR);
        } catch (FieldFormatException e) {
            System.out.println("오류: " + e.getMessage());
        }
        // 19바이트는 한글 한 글자(2바이트)의 가운데라, 마지막 글자가 깨진다.
        byte[] cut = Arrays.copyOf(name.getBytes(EUC_KR), 19);
        System.out.println("19바이트에서 그냥 자른 결과: [" + new String(cut, EUC_KR) + "]");
        byte[] safe = Fields.textTruncated(name, 19, EUC_KR);
        System.out.println("글자 단위로 자른 결과    : [" + new String(safe, EUC_KR) + "]");
    }

    // EUC-KR 로 바꿀 수 없는 글자가 getBytes 에서는 '?' 가 되고, Fields.text 에서는 오류가 되는 것을 확인한다.
    static void unmappable() {
        // Java 는 MS949 를 x-windows-949 라는 이름으로 지원한다.
        Charset ms949 = Charset.forName("x-windows-949");
        System.out.println("한글 음절 11172자 가운데 EUC-KR " + countSyllables(EUC_KR) + "자, MS949 " + countSyllables(ms949) + "자");
        String name = "김똠";
        byte[] plain = name.getBytes(EUC_KR);
        System.out.println("getBytes(EUC-KR) : " + hex(plain) + " -> [" + new String(plain, EUC_KR) + "]");
        byte[] wide = name.getBytes(ms949);
        System.out.println("getBytes(MS949)  : " + hex(wide) + " -> [" + new String(wide, ms949) + "]");
        try {
            Fields.text(name, 20, EUC_KR);
        } catch (FieldFormatException e) {
            System.out.println("오류: " + e.getMessage());
        }
    }

    // 이체 요청 전문 140바이트(헤더 40 + 데이터 100)를 필드 순서대로 이어 붙인다.
    // UTF-8 로 조립하면 한글 필드도 필드 길이는 맞지만, 받는 쪽이 EUC-KR 로 읽으면 글자가 깨진다.
    static void build(Charset charset) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // 헤더 40바이트
        out.writeBytes(Fields.text("0200", 4, charset));            // 전문 종별 코드
        out.writeBytes(Fields.text("TRF1", 4, charset));            // 업무 구분 코드
        out.writeBytes(Fields.numeric(1, 10));                      // 거래 고유번호
        out.writeBytes(Fields.numeric(20261209153000L, 14));        // 전송 일시
        out.writeBytes(Fields.text("", 4, charset));                // 응답 코드
        out.writeBytes(Fields.text("", 4, charset));                // 예비
        // 데이터 100바이트
        out.writeBytes(Fields.text("1002003004005", 16, charset));  // 출금 계좌번호
        out.writeBytes(Fields.numeric(999, 3));                     // 입금 기관 코드
        out.writeBytes(Fields.text("3333012345678", 16, charset));  // 입금 계좌번호
        out.writeBytes(Fields.numeric(50_000, 13));                 // 이체 금액
        out.writeBytes(Fields.text("홍길동", 20, charset));          // 받는 분 이름
        out.writeBytes(Fields.text("12월 회비", 20, charset));       // 보내는 분 메모
        out.writeBytes(Fields.text("", 12, charset));               // 예비
        byte[] message = out.toByteArray();

        System.out.println("문자 집합: " + charset + ", 전문 길이: " + message.length + "바이트");
        System.out.println("헤더  : [" + new String(message, 0, 40, charset) + "]");
        System.out.println("데이터: [" + new String(message, 40, message.length - 40, charset) + "]");
        // 받는 쪽은 EUC-KR로 89번째 바이트부터 20바이트를 받는 분 이름으로 읽는다.
        System.out.println("받는 분 이름(89~108바이트, EUC-KR로 읽음): [" + new String(message, 88, 20, EUC_KR) + "]");
    }

    // '가'부터 '힣'까지 한글 음절 11172자 가운데 이 문자 집합으로 바꿀 수 있는 글자 수를 센다.
    static int countSyllables(Charset charset) {
        CharsetEncoder encoder = charset.newEncoder();
        int count = 0;
        for (char c = '가'; c <= '힣'; c++) {
            if (encoder.canEncode(c)) {
                count++;
            }
        }
        return count;
    }

    static void show(String label, byte[] field, Charset charset) {
        System.out.println(label + " -> [" + new String(field, charset) + "] " + field.length + "바이트");
    }

    static String hex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X ", b));
        }
        return sb.toString().trim();
    }
}
