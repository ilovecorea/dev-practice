public class RecPat {
    sealed interface Shape permits Circle, Rect {}
    record Point(int x, int y) {}
    record Circle(Point center, int r) implements Shape {}
    record Rect(Point topLeft, Point bottomRight) implements Shape {}

    static String describe(Shape s) {
        return switch (s) {
            case Circle(Point(var x, var y), var r) -> "Circle at (" + x + ", " + y + ") r=" + r;
            case Rect(Point(int x1, int y1), Point(int x2, int y2)) -> "Rect area " + (x2 - x1) * (y2 - y1);
        };
    }

    public static void main(String[] args) {
        System.out.println(describe(new Circle(new Point(1, 2), 5)));
        System.out.println(describe(new Rect(new Point(0, 0), new Point(4, 3))));
    }
}
