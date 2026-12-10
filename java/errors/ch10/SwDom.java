public class SwDom {
    static String describe(Object o) {
        return switch (o) {
            case Integer i -> "Integer " + i;
            case Integer i when i > 100 -> "big Integer " + i;
            default -> "other";
        };
    }
}
