// 중급 12편 "Java 25의 ScopedValue" 절. 글에 실린 코드 그대로다.
public class Scoped {
    static final ScopedValue<String> USER = ScopedValue.newInstance();

    public static void main(String[] args) throws InterruptedException {
        ScopedValue.where(USER, "teller01").run(() -> {
            System.out.println("요청 처리: " + USER.get());
            audit();
        });
        System.out.println("범위 밖: " + USER.isBound());
    }

    static void audit() {
        System.out.println("감사 기록: " + USER.get());
    }
}
