public class InstPat {
    static String describe(Object o) {
        if (o instanceof String s && !s.isEmpty()) {
            return "String " + s.length();
        }
        if (o instanceof Integer i) {
            return "Integer " + (i + 1);
        }
        return "other";
    }

    public static void main(String[] args) {
        System.out.println(describe("hello") + ", " + describe(41) + ", " + describe("") + ", " + describe(3.5));
    }
}
