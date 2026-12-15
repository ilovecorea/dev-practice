package demo;

/**
 * 실행 중인 Java 버전을 출력하는 클래스.
 * 빌드 도구와 JDK 조합을 확인할 때 컴파일 대상으로 쓴다.
 */
public class Hello {
    /** 이 클래스를 실행한 JVM 의 버전(예: 25.0.5.1+2-LTS)을 출력한다. */
    public static void main(String[] args) {
        System.out.println("hello " + Runtime.version());
    }
}
