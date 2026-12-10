// 4편 「IO 클래스로 콘솔 입출력하기」
// 이름을 입력받아 인사말을 출력한다.
//   echo "Kim" | java Ask.java
void main() {
    String name = IO.readln("이름: ");
    IO.println("안녕하세요, " + name + "님");
}
