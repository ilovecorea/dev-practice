public class Fall {
    static String kind(String day) {
        String r;
        switch (day) {
            case "SAT":
            case "SUN":
                r = "weekend";
                break;
            case "MON":
                r = "start";
            default:
                r = "weekday";
        }
        return r;
    }

    public static void main(String[] args) {
        System.out.println(kind("SAT") + " " + kind("MON") + " " + kind("TUE"));
    }
}
