// 4편 「간결한 소스 파일의 규칙」
// 간결한 소스 파일에서는 java.base 모듈의 클래스(여기서는 java.util.List)를 import 없이 쓸 수 있다.
//   java Names.java
void main() {
    var names = List.of("Kim", "Lee", "Park");
    for (var name : names) {
        IO.println(name + ": " + name.length());
    }
}
