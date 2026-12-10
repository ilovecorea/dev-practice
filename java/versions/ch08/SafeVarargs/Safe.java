import java.util.ArrayList;
import java.util.List;

public class Safe {
    @SafeVarargs
    private <T> List<T> listOf(T... items) {
        List<T> list = new ArrayList<>();
        for (T item : items) {
            list.add(item);
        }
        return list;
    }

    public static void main(String[] args) {
        System.out.println(new Safe().listOf("a", "b"));
    }
}
