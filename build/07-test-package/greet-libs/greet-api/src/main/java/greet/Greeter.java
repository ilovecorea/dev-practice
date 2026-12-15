package greet;

/**
 * 인사말을 만드는 인터페이스.
 *
 * <p>구현체는 다른 라이브러리(greet-ko, greet-en)에 있고, 앱은 {@link java.util.ServiceLoader} 로
 * 클래스패스에 있는 구현체를 모두 찾는다. 구현체를 알리는 방법은 각 라이브러리의
 * {@code META-INF/services/greet.Greeter} 파일(서비스 파일)에 구현 클래스 이름을 적는 것이다.
 */
public interface Greeter {
    /** 이름을 받아 인사말을 돌려준다. */
    String greet(String name);
}
