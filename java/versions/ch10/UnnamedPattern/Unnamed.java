public class Unnamed {
    sealed interface Shape permits Circle, Rect {}
    record Point(int x, int y) {}
    record Circle(Point center, int r) implements Shape {}
    record Rect(Point topLeft, Point bottomRight) implements Shape {}

    static String radius(Shape s) {
        return switch (s) {
            case Circle(_, var r) -> "r=" + r;
            case Rect _ -> "no radius";
        };
    }

    public static void main(String[] args) {
        System.out.println(radius(new Circle(new Point(1, 2), 5)) + ", "
                + radius(new Rect(new Point(0, 0), new Point(4, 3))));
    }
}
