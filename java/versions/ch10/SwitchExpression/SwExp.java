public class SwExp {
    static String kind(String day) {
        return switch (day) {
            case "SAT", "SUN" -> "weekend";
            case "MON" -> "start";
            default -> "weekday";
        };
    }

    public static void main(String[] args) {
        System.out.println(kind("SAT") + " " + kind("MON") + " " + kind("TUE"));
    }
}
