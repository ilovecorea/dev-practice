// 익명 클래스 안의 this 는 익명 클래스의 객체이고,
// 람다 안의 this 는 람다를 감싼 객체다.
public class ThisDemo {
    private final String name = "ThisDemo";

    void run() {
        Runnable anonymous = new Runnable() {
            @Override
            public void run() {
                System.out.println("익명 클래스의 this: "
                        + this.getClass().getName());
            }
        };
        Runnable lambda = () -> System.out.println("람다의 this: "
                + this.getClass().getName() + ", name=" + this.name);

        anonymous.run();
        lambda.run();
    }

    public static void main(String[] args) {
        new ThisDemo().run();
    }
}
