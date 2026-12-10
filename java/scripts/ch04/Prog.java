// 4편 「여러 파일 실행하기」
// Prog 는 같은 폴더의 Helper.java 에 있는 Helper 클래스를 호출한다.
//   java Prog.java                 (Java 25: Helper.java 도 찾아 함께 컴파일한다)
//   javac Prog.java && java Prog   (Java 21까지: 먼저 컴파일해야 한다)
class Prog {
    public static void main(String[] args) {
        Helper.run();
    }
}
