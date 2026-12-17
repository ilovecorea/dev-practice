import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

// 같은 클래스를 서로 다른 클래스 로더로 계속 읽어 메타스페이스를 채운다.
public class MetaspaceOomDemo {

    public static class Payload {
    }

    static class Loader extends ClassLoader {
        private final byte[] bytes;

        Loader(byte[] bytes) {
            super(null);
            this.bytes = bytes;
        }

        Class<?> load() {
            return defineClass("MetaspaceOomDemo$Payload", bytes, 0, bytes.length);
        }
    }

    public static void main(String[] args) throws IOException {
        byte[] bytes;
        try (InputStream in = MetaspaceOomDemo.class
                        .getResourceAsStream("MetaspaceOomDemo$Payload.class");
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int n;
            while ((n = in.read(buffer)) != -1) {
                out.write(buffer, 0, n);
            }
            bytes = out.toByteArray();
        }
        List<Class<?>> classes = new ArrayList<>();
        try {
            while (true) {
                classes.add(new Loader(bytes).load());
            }
        } catch (OutOfMemoryError e) {
            int count = classes.size();
            classes = null;
            System.out.println("읽은 클래스 "
                    + (count > 1000 ? "1000개 초과" : count + "개") + ", " + e);
        }
    }
}
