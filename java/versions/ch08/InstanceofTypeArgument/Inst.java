import java.util.ArrayList;
import java.util.List;

public class Inst {
    public static void main(String[] args) {
        List<String> list = new ArrayList<>();
        if (list instanceof ArrayList<String>) {
            System.out.println("ArrayList");
        }
    }
}
