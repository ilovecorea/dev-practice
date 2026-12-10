import java.util.Arrays;

sealed interface Shape {}

record Circle(double r) implements Shape {}

record Square(double side) implements Shape {}

public class Permitted {
    public static void main(String[] args) {
        System.out.println(Arrays.toString(Shape.class.getPermittedSubclasses()));
    }
}
