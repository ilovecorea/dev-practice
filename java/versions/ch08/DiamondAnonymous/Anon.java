import java.util.Comparator;

public class Anon {
    public static void main(String[] args) {
        Comparator<String> byLength = new Comparator<>() {
            @Override
            public int compare(String a, String b) {
                return Integer.compare(a.length(), b.length());
            }
        };
        System.out.println(byLength.compare("fig", "apple"));
    }
}
