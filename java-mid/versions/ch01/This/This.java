// 중급 1편 "람다식의 this" 절. 글에 실린 코드 그대로다.
public class This {
    private final String name = "outer";

    @Override
    public String toString() {
        return "This(" + name + ")";
    }

    void run() {
        Runnable anon = new Runnable() {
            @Override
            public void run() {
                System.out.println("anonymous: " + this.getClass().getName());
            }
        };
        Runnable lambda = () -> System.out.println("lambda: " + this);
        anon.run();
        lambda.run();
    }

    public static void main(String[] args) {
        new This().run();
    }
}
