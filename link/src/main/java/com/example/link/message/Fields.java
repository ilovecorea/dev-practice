package com.example.link.message;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CharsetEncoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * 2편 "필드를 만드는 클래스"에서 만든다. 3편부터는 Layout 이 이 클래스를 불러 쓴다.
 * 고정 길이 전문은 필드를 자릿수가 아니라 바이트 길이로 세므로, 모든 메서드가 정해진 길이의 byte[] 를 돌려준다.
 * 값이 필드에 들어가지 않으면 잘라 내거나 바꾸지 않고 FieldFormatException 을 던진다.
 */
// 고정 길이 전문의 필드 값을 바이트로 만든다.
public final class Fields {

    // 실습 전문의 문자 집합이다. 한글 한 글자가 2바이트다(UTF-8 은 3바이트).
    public static final Charset EUC_KR = Charset.forName("EUC-KR");

    private Fields() {
    }

    // 숫자 필드 9(n): 앞을 0으로 채운다.
    public static byte[] numeric(long value, int length) {
        // 9(n) 필드에는 부호 자리가 없다.
        if (value < 0) {
            throw new FieldFormatException("음수는 숫자 필드에 넣을 수 없습니다: " + value);
        }
        String digits = Long.toString(value);
        // 자릿수가 넘으면 앞자리를 버려야 하고 그러면 금액이 바뀐다. 그래서 오류를 낸다.
        if (digits.length() > length) {
            throw new FieldFormatException("숫자 " + digits + "는 " + digits.length() + "자리라 필드 길이 " + length + "자리를 넘습니다");
        }
        return ("0".repeat(length - digits.length()) + digits).getBytes(StandardCharsets.US_ASCII);
    }

    // 소수점이 있는 숫자 필드 9(i)V9(f): 소수점은 넣지 않고 자릿수로만 구분한다.
    public static byte[] decimal(BigDecimal value, int intDigits, int fracDigits) {
        BigDecimal scaled;
        try {
            // UNNECESSARY 는 반올림이 필요하면 예외를 던진다. 소수 자릿수가 넘는 값이 조용히 반올림되지 않게 한다.
            scaled = value.setScale(fracDigits, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new FieldFormatException("값 " + value + "의 소수 자릿수가 " + fracDigits + "자리를 넘습니다");
        }
        if (scaled.signum() < 0) {
            throw new FieldFormatException("음수는 숫자 필드에 넣을 수 없습니다: " + value);
        }
        // 3.25 를 9(3)V9(4) 로 만들면 소수점 없이 0032500 이 된다.
        return numeric(scaled.unscaledValue().longValueExact(), intDigits + fracDigits);
    }

    // 문자 필드 X(n): 바이트 길이로 세고, 뒤를 공백으로 채운다. 길이를 넘으면 예외를 던진다.
    public static byte[] text(String value, int length, Charset charset) {
        // 글자 수가 아니라 문자 집합으로 바꾼 바이트 수로 길이를 비교한다.
        byte[] encoded = encode(value, charset);
        if (encoded.length > length) {
            throw new FieldFormatException("\"" + value + "\"는 " + charset + "로 " + encoded.length + "바이트라 필드 길이 " + length + "바이트를 넘습니다");
        }
        return pad(encoded, length);
    }

    // 문자 필드 X(n): 길이를 넘으면 글자 단위로 잘라 남는 바이트를 공백으로 채운다.
    public static byte[] textTruncated(String value, int length, Charset charset) {
        ByteBuffer out = ByteBuffer.allocate(length);
        // 한 글자씩 바이트로 바꿔 넣는다. 바이트 배열을 그냥 자르면 한글 2바이트 가운데 1바이트만 남아 글자가 깨진다.
        for (int cp : value.codePoints().toArray()) {
            byte[] one = encode(Character.toString(cp), charset);
            if (out.remaining() < one.length) {
                break;
            }
            out.put(one);
        }
        return pad(Arrays.copyOf(out.array(), out.position()), length);
    }

    // 문자 집합에 없는 글자가 있으면 '?'로 대체하지 않고 예외를 던진다.
    static byte[] encode(String value, Charset charset) {
        // String.getBytes 는 바꿀 수 없는 글자를 오류 없이 '?' 로 바꾼다. REPORT 로 정하면 예외가 난다.
        CharsetEncoder encoder = charset.newEncoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT);
        try {
            ByteBuffer buffer = encoder.encode(CharBuffer.wrap(value));
            return Arrays.copyOf(buffer.array(), buffer.limit());
        } catch (CharacterCodingException e) {
            // 오류 메시지에 넣으려고, 바꿀 수 없는 글자만 다시 골라낸다.
            String bad = value.codePoints()
                    .filter(cp -> !charset.newEncoder().canEncode(Character.toString(cp)))
                    .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
                    .toString();
            throw new FieldFormatException("\"" + value + "\"에 " + charset + "로 바꿀 수 없는 글자가 있습니다: " + bad);
        }
    }

    // 남는 바이트를 공백(0x20)으로 채운다. String.format 은 글자 수로 채우므로 한글이 있으면 바이트 길이가 맞지 않는다.
    private static byte[] pad(byte[] encoded, int length) {
        byte[] field = Arrays.copyOf(encoded, length);
        Arrays.fill(field, encoded.length, length, (byte) ' ');
        return field;
    }
}
