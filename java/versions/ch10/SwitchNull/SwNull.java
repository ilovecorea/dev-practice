public class SwNull {
    static String describe(Object o) {
        return switch (o) {
            case Integer i -> "Integer " + i;
            default -> "other";
        };
    }

    public static void main(String[] args) {
        System.out.println(describe(null));
    }
}
