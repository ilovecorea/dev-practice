// 중급 10편 "Thread.stop()과 suspend()" 절.
// suspend() 를 호출하는 오래된 라이브러리 대신 만든 예제다. Java 8용으로 컴파일해 JAR로 묶은 뒤 실행한다.
//  - Java 25로 실행하면 컴파일 오류 없이 시작되고, suspend() 를 호출하는 순간 NoSuchMethodError 가 발생한다.
//  - Java 21의 jdeprscan 은 이 JAR가 제거 예정 API를 쓰는 곳을 찾는다. Java 25의 jdeprscan 은 찾지 못한다.
// 글에서는 Java 8의 javac 로 컴파일한다. 여기서는 Java 8이 없어도 되게 각 JDK의 javac 에 --release 8 을 넘긴다.
public class OldLib {
    public static void main(String[] args) {
        Thread t = new Thread(() -> {});
        System.out.println("suspend 호출 전");
        t.suspend();
    }
}
