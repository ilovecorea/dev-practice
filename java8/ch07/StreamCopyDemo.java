import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

// InputStream.readAllBytes, transferTo (Java 9) 를 Java 8 코드로 대체한다.
public class StreamCopyDemo {

    // InputStream.readAllBytes 대신
    static byte[] readAllBytes(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        copy(in, out);
        return out.toByteArray();
    }

    // InputStream.transferTo 대신: 버퍼에 읽어 쓰기를 반복한다.
    static long copy(InputStream in, OutputStream out) throws IOException {
        byte[] buffer = new byte[8192];
        long total = 0;
        int n;
        while ((n = in.read(buffer)) != -1) {
            out.write(buffer, 0, n);
            total += n;
        }
        return total;
    }

    public static void main(String[] args) throws IOException {
        byte[] data = "110-001,입금,30000".getBytes(StandardCharsets.UTF_8);

        try (InputStream in = new ByteArrayInputStream(data)) {
            byte[] read = readAllBytes(in);
            System.out.println("readAllBytes  " + read.length + "바이트, "
                    + new String(read, StandardCharsets.UTF_8));
        }

        ByteArrayOutputStream target = new ByteArrayOutputStream();
        try (InputStream in = new ByteArrayInputStream(data)) {
            System.out.println("transferTo    " + copy(in, target)
                    + "바이트 복사, 대상 " + target.size() + "바이트");
        }
    }
}
