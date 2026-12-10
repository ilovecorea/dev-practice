// 7편 「default 메서드의 충돌」
// 두 인터페이스에 같은 default 메서드가 있는데 Duck 이 재정의하지 않았다.
interface Walker {
    default String move() { return "walk"; }
}

interface Swimmer {
    default String move() { return "swim"; }
}

class Duck implements Walker, Swimmer {}
