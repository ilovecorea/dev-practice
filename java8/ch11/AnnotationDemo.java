import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// 리플렉션으로 @FixedLength 를 읽어 고정 길이 문자열을 만든다.
public class AnnotationDemo {

    static final Charset EUC_KR = Charset.forName("EUC-KR");

    static String toFixed(Object message) throws IllegalAccessException {
        List<Field> fields = new ArrayList<>();
        for (Field f : message.getClass().getDeclaredFields()) {
            if (f.isAnnotationPresent(FixedLength.class)) {
                fields.add(f);
            }
        }
        // getDeclaredFields 의 순서는 보장되지 않으므로 order 로 정렬한다.
        fields.sort(Comparator.comparingInt(
                f -> f.getAnnotation(FixedLength.class).order()));

        StringBuilder sb = new StringBuilder();
        for (Field f : fields) {
            int length = f.getAnnotation(FixedLength.class).value();
            f.setAccessible(true);
            String value = String.valueOf(f.get(message));
            int bytes = value.getBytes(EUC_KR).length;
            if (bytes > length) {
                throw new IllegalArgumentException(
                        f.getName() + " 길이 초과: " + bytes + " > " + length);
            }
            sb.append(value);
            for (int i = bytes; i < length; i++) {
                sb.append(' ');
            }
        }
        return sb.toString();
    }

    public static void main(String[] args) throws Exception {
        TransferRequest req = new TransferRequest();
        String text = toFixed(req);
        System.out.println("[" + text + "] "
                + text.getBytes(EUC_KR).length + "바이트");

        req.amount = "1234567890123";
        try {
            toFixed(req);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
}
