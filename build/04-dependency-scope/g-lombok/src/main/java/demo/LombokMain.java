package demo;

/** Lombok이 만든 getName() 을 호출해 값을 출력한다. */
public class LombokMain {
    public static void main(String[] args) {
        System.out.println(new Person("Kim").getName());
    }
}
