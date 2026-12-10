public class EnumMiss {
    enum Level { LOW, MID, HIGH }

    static int weight(Level l) {
        return switch (l) {
            case LOW -> 1;
            case MID -> 5;
        };
    }
}
