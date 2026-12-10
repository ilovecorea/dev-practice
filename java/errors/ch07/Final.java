// 7편 「final로 상속 막기」
// Leaf 는 Base 의 final 메서드를 재정의하고, Child 는 final 클래스 Leaf 를 상속한다. 둘 다 컴파일 오류다.
class Base {
    final String kind() { return "base"; }
}

final class Leaf extends Base {
    String kind() { return "leaf"; }
}

class Child extends Leaf {}
