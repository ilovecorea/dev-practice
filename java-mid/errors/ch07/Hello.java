// 중급 7편 "-source와 -target의 문제" 절.
// String.isBlank() 는 Java 11에서 추가된 메서드다. --release 8 로 컴파일하면 Java 8의 API로 검사하므로
// 컴파일 단계에서 오류가 발생한다. -source 8 -target 8 로 컴파일했을 때의 결과는 versions/ch07/SourceTarget 에 있다.
public class Hello {
    public static void main(String[] args) {
        String name = args.length > 0 ? args[0] : " ";
        System.out.println(name.isBlank() ? "이름 없음" : "안녕, " + name);
    }
}
