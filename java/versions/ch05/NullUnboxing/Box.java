// 5편 「null 언박싱과 예외 메시지」
// javac -g 로 컴파일해 실행한다. Java 8과 11은 메시지 없이 줄 번호만, 17부터는 변수 이름까지 출력한다.
//
//
//
//
public class Box {
    public static void main(String[] args) {
        Integer n = null;
        int v = n;
    }
}
