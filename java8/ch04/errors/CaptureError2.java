// 람다가 읽는 지역 변수는 람다 밖에서도 값을 바꿀 수 없다.
public class CaptureError2 {
    public static void main(String[] args) {
        String prefix = "입금";
        Runnable r = () -> System.out.println(prefix);
        prefix = "출금";
        r.run();
    }
}
