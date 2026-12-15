// static 필드가 클래스 로더마다 따로 생기는지 확인할 클래스
public class Counter {

    static int count;

    public static int increment() {
        return ++count;
    }
}
