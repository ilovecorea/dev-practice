public class Str {
    public static void main(String[] args) {
        String s = "  hello  ";
        System.out.println("[" + s.strip() + "]");
        System.out.println("   ".isBlank() + " " + "   ".isEmpty());
        System.out.println("ab".repeat(3));
        System.out.println("a\nb\nc".lines().count());
    }
}
