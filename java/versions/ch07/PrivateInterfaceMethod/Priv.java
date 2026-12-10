public class Priv {
    interface Formatter {
        default String bold(String s) { return wrap(s, "**"); }
        default String code(String s) { return wrap(s, "`"); }
        private String wrap(String s, String mark) { return mark + s + mark; }
    }

    public static void main(String[] args) {
        Formatter f = new Formatter() {};
        System.out.println(f.bold("Java") + " " + f.code("javac"));
    }
}
