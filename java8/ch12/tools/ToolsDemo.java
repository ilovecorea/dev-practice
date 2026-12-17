import java.util.function.DoubleFunction;

// 네 가지 방식으로 만든 equals, hashCode 가 같은 값, NaN, 0.0 과 -0.0 을
// 어떻게 비교하는지 보고,
// equals 를 백만 번 호출한 시간을 잰다.
public class ToolsDemo {

    static void check(String name, DoubleFunction<Object> create) {
        boolean same = create.apply(1.5).equals(create.apply(1.5));
        boolean hash = create.apply(1.5).hashCode() == create.apply(1.5).hashCode();
        boolean nan = create.apply(Double.NaN).equals(create.apply(Double.NaN));
        boolean zero = create.apply(0.0).equals(create.apply(-0.0));

        Object a = create.apply(1.5);
        Object b = create.apply(1.5);
        for (int i = 0; i < 1_000_000; i++) {   // JIT 컴파일이 끝나게 먼저 실행한다
            a.equals(b);
        }
        long start = System.nanoTime();
        for (int i = 0; i < 1_000_000; i++) {
            a.equals(b);
        }
        long ms = (System.nanoTime() - start) / 1_000_000;

        System.out.printf("%-10s 같은 값: %-5s 해시 같음: %-5s NaN끼리: %-5s"
                + " 0.0과 -0.0: %-5s 백만 번: %dms%n",
                name, same, hash, nan, zero, ms);
    }

    public static void main(String[] args) {
        check("Objects", v -> new ObjectsRate("BASE", v));
        check("Lombok", v -> new LombokRate("BASE", v));
        check("Commons", v -> new CommonsRate("BASE", v));
        check("Reflection", v -> new ReflectionRate("BASE", v));
    }
}
