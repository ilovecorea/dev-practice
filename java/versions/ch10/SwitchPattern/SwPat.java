public class SwPat {
    static String describe(Object o) {
        return switch (o) {
            case null -> "null";
            case Integer i when i > 100 -> "big Integer " + i;
            case Integer i -> "Integer " + i;
            case String s -> "String " + s.length();
            default -> "other " + o.getClass().getSimpleName();
        };
    }

    public static void main(String[] args) {
        System.out.println(describe(7) + ", " + describe(500) + ", " + describe(null));
    }
}
