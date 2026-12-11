// 중급 7편 "-source와 -target의 문제" 절.
// JDK 25의 javac 에 -source 8 -target 8 을 넘겨 컴파일하면 경고만 나오고 클래스 파일이 만들어진다.
// 이 클래스를 Java 8로 실행하면 Java 8에 없는 isBlank() 를 호출하는 줄에서 NoSuchMethodError 가 발생한다.
public class Hello {
    public static void main(String[] args) {
        String name = args.length > 0 ? args[0] : " ";
        System.out.println(name.isBlank() ? "이름 없음" : "안녕, " + name);
    }
}
