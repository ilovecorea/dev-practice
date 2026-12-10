import java.util.ArrayList;
import java.util.List;

public class Raw {
    public static void main(String[] args) {
        List names = new ArrayList();
        names.add("Kim");
        names.add(42);
        String first = (String) names.get(0);
        String second = (String) names.get(1);
    }
}
