import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

// 상속한 클래스는 부모의 내부 구현에 따라 동작이 바뀌고,
// 감싼 클래스는 바뀌지 않는다.
public class CompositionDemo {

    // HashMap 을 상속해 put 을 기록한다.
    static class LoggingMap extends HashMap<String, Long> {
        private static final long serialVersionUID = 1L;
        int logged;

        @Override
        public Long put(String key, Long value) {
            logged++;
            return super.put(key, value);
        }
    }

    // Map 을 필드로 두고 필요한 메서드만 감싼다.
    static class LimitTable {
        private final Map<String, Long> limits = new HashMap<>();
        int logged;

        void put(String key, Long value) {
            logged++;
            limits.put(key, value);
        }

        void putAll(Map<String, Long> others) {
            for (Map.Entry<String, Long> e : others.entrySet()) {
                put(e.getKey(), e.getValue());
            }
        }

        int size() {
            return limits.size();
        }
    }

    public static void main(String[] args) {
        Map<String, Long> input = new LinkedHashMap<>();
        input.put("ATM", 1_000_000L);
        input.put("WEB", 5_000_000L);

        LoggingMap inherited = new LoggingMap();
        inherited.putAll(input);
        System.out.println("상속: 크기 " + inherited.size()
                + ", 기록 " + inherited.logged);

        LimitTable composed = new LimitTable();
        composed.putAll(input);
        System.out.println("컴포지션: 크기 " + composed.size()
                + ", 기록 " + composed.logged);
    }
}
