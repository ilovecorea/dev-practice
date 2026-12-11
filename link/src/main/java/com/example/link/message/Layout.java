package com.example.link.message;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 3편 "필드와 레이아웃 정의"에서 만든다. 4편부터 9편까지 모든 전문과 8편의 파일 레코드가 이 클래스를 쓴다.
 * 필드의 시작 위치를 코드에 숫자로 적지 않고, 필드 길이를 차례로 더해 계산한다.
 * 그래서 필드 하나의 길이가 바뀌어도 정의 한 곳만 고치면 된다.
 */
// 전문 레이아웃: 필드 정의 목록으로 전문을 만들고 읽는다.
public final class Layout {

    // 패턴 글자 u 는 연도이고, y 는 기원(era)과 함께 읽는 연도다. 전문에는 기원이 없으므로 u 를 쓴다.
    static final DateTimeFormatter DATETIME = DateTimeFormatter.ofPattern("uuuuMMddHHmmss");

    private final String name;
    private final Charset charset;
    private final List<FieldSpec> fields;
    private final int[] offsets;
    private final int length;

    public Layout(String name, Charset charset, List<FieldSpec> fields) {
        this.name = name;
        this.charset = charset;
        this.fields = List.copyOf(fields);
        this.offsets = new int[fields.size()];
        Set<String> names = new HashSet<>();
        // 앞 필드들의 길이를 더한 값이 이 필드의 시작 위치(0부터 센 바이트 위치)다.
        int offset = 0;
        for (int i = 0; i < fields.size(); i++) {
            if (!names.add(fields.get(i).name())) {
                throw new IllegalArgumentException(name + " 레이아웃에 같은 필드 이름이 두 번 있습니다: " + fields.get(i).name());
            }
            offsets[i] = offset;
            offset += fields.get(i).length();
        }
        this.length = offset;
    }

    public String name() {
        return name;
    }

    public int length() {
        return length;
    }

    public List<FieldSpec> fields() {
        return fields;
    }

    // 필드 이름과 값으로 전문을 만든다.
    public byte[] encode(Map<String, Object> values) {
        ByteArrayOutputStream out = new ByteArrayOutputStream(length);
        for (FieldSpec f : fields) {
            // 값이 빠진 필드를 공백이나 0 으로 채워 보내지 않고 오류를 낸다.
            if (!values.containsKey(f.name())) {
                throw new FieldFormatException(name + " 전문의 " + f.label() + " 값이 없습니다");
            }
            Object v = values.get(f.name());
            try {
                out.writeBytes(switch (f.type()) {
                    case NUMBER -> Fields.numeric(((Number) v).longValue(), f.length());
                    case DECIMAL -> Fields.decimal((BigDecimal) v, f.length() - f.scale(), f.scale());
                    case DATETIME -> Fields.numeric(Long.parseLong(DATETIME.format((LocalDateTime) v)), f.length());
                    case TEXT -> Fields.text(v == null ? "" : (String) v, f.length(), charset);
                });
            // 어느 필드에서 난 오류인지 알 수 있게 필드의 한글 이름을 앞에 붙인다.
            } catch (FieldFormatException e) {
                throw new FieldFormatException(f.label() + ": " + e.getMessage());
            }
        }
        return out.toByteArray();
    }

    // 전문을 필드 이름과 값으로 읽는다.
    public Map<String, Object> decode(byte[] message) {
        // 길이가 다르면 뒤 필드의 위치가 모두 어긋나므로, 필드를 읽기 전에 전체 길이부터 확인한다.
        if (message.length != length) {
            throw new MessageFormatException(name + " 전문 길이가 " + message.length + "바이트라 레이아웃 길이 " + length + "바이트와 다릅니다");
        }
        Map<String, Object> values = new LinkedHashMap<>();
        for (int i = 0; i < fields.size(); i++) {
            FieldSpec f = fields.get(i);
            values.put(f.name(), read(f, message, offsets[i]));
        }
        return values;
    }

    // 필드 하나를 읽는다. 오류 메시지에는 규격서처럼 1부터 센 바이트 위치를 넣는다.
    private Object read(FieldSpec f, byte[] message, int offset) {
        String where = f.label() + "(" + (offset + 1) + "-" + (offset + f.length()) + ")";
        if (f.type() == FieldType.TEXT) {
            try {
                // new String(bytes, charset) 은 읽을 수 없는 바이트를 오류 없이 다른 글자로 바꾼다. REPORT 로 정해 예외가 나게 한다.
                String s = charset.newDecoder()
                        .onMalformedInput(CodingErrorAction.REPORT)
                        .onUnmappableCharacter(CodingErrorAction.REPORT)
                        .decode(ByteBuffer.wrap(message, offset, f.length()))
                        .toString();
                // 보낼 때 뒤에 채운 공백을 뗀다. 값 앞이나 가운데 공백은 그대로 둔다.
                return s.replaceFirst(" +$", "");
            } catch (CharacterCodingException e) {
                throw new MessageFormatException(where + "의 값을 " + charset + "로 읽을 수 없습니다");
            }
        }
        String digits = new String(message, offset, f.length(), StandardCharsets.US_ASCII);
        // 숫자 필드에 공백이나 문자가 있으면 위치가 어긋났거나 상대가 잘못 채운 것이다. 0 으로 읽지 않고 오류를 낸다.
        if (!digits.chars().allMatch(c -> c >= '0' && c <= '9')) {
            throw new MessageFormatException(where + "에 숫자가 아닌 값이 있습니다: [" + digits + "]");
        }
        return switch (f.type()) {
            case NUMBER -> Long.parseLong(digits);
            // 소수점이 없는 숫자열에 소수 자릿수를 적용한다. 0032500 과 소수 4자리면 3.2500 이다.
            case DECIMAL -> new BigDecimal(new BigInteger(digits), f.scale());
            case DATETIME -> {
                try {
                    yield LocalDateTime.parse(digits, DATETIME);
                } catch (DateTimeParseException e) {
                    throw new MessageFormatException(where + "의 값이 날짜와 시각 형식(yyyyMMddHHmmss)이 아닙니다: [" + digits + "]");
                }
            }
            // TEXT 는 위에서 이미 돌려주었으므로 여기까지 오지 않는다.
            case TEXT -> throw new IllegalStateException();
        };
    }

    // 규격서와 대조할 레이아웃 표를 만든다.
    public String describe() {
        StringBuilder sb = new StringBuilder(name + " (" + charset + ", " + length + "바이트)\n");
        for (int i = 0; i < fields.size(); i++) {
            FieldSpec f = fields.get(i);
            sb.append(String.format("%2d  %-16s %-10s %3d-%-3d  %s%n",
                    i + 1, f.name(), f.format(), offsets[i] + 1, offsets[i] + f.length(), f.label()));
        }
        return sb.toString();
    }
}
