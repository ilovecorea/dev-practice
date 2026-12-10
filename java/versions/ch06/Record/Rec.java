import java.util.*;

public class Rec {
    public static void main(String[] args) {
        record Score(String name, int value) {}
        var scores = new ArrayList<>(List.of(new Score("Kim", 80), new Score("Lee", 95)));
        scores.sort(Comparator.comparingInt(Score::value).reversed());
        System.out.println(scores.get(0));
    }
}
