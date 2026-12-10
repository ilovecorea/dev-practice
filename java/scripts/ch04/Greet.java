// 4편 「main 메서드 선택 순서」
// static 이 아니고 매개변수도 없는 main 이다. Java 25의 java 명령은 객체를 만든 뒤 이 메서드를 호출한다.
//   java Greet.java
class Greet {
    void main() {
        System.out.println("instance main");
    }
}
