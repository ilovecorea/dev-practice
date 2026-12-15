package demo;

/**
 * 실습 프로젝트의 유일한 애플리케이션 클래스다.
 * Maven과 Gradle이 같은 src 폴더를 그대로 빌드하는지 확인하려고 아주 작게 만들었다.
 */
public class Hello {
    /**
     * 이름을 받아 인사말을 돌려준다.
     * "다시 빌드할 때의 차이" 절에서는 이 메서드가 돌려주는 문자열만 바꿔
     * Gradle의 컴파일 회피(메서드 본문만 바뀌면 테스트 소스를 다시 컴파일하지 않음)를 확인한다.
     */
    public static String greet(String name) {
        return "Hello, " + name;
    }

    /** JAR를 만든 뒤 java -cp 로 실행해 볼 수 있게 둔 진입점이다. */
    public static void main(String[] args) {
        System.out.println(greet("Maven"));
    }
}
