import java.io.BufferedReader;
import java.io.StringReader;

public class TwrVar {
    public static void main(String[] args) throws Exception {
        BufferedReader reader = new BufferedReader(new StringReader("line1\nline2"));
        try (reader) {
            System.out.println(reader.readLine());
        }
    }
}
