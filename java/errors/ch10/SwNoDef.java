public class SwNoDef {
    static String describe(Object o) {
        return switch (o) {
            case Integer i -> "Integer " + i;
            case String s -> "String " + s;
        };
    }
}
