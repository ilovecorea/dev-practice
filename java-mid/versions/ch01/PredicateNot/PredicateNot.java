// 중급 1편: Predicate.not (Java 11)
import java.util.function.Predicate;

public class PredicateNot {
    public static void main(String[] args) {
        Predicate<String> notEmpty8 = ((Predicate<String>) String::isEmpty).negate();
        Predicate<String> notEmpty = Predicate.not(String::isEmpty);
        System.out.println(notEmpty8.test("a") + " " + notEmpty.test("a") + " " + notEmpty.test(""));
    }
}
