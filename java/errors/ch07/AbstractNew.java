// 7편 「추상 클래스와 메서드 재정의」
// 추상 클래스의 객체는 new 로 직접 만들 수 없다.
abstract class Shape {
    abstract double area();
}

class AbstractNew {
    public static void main(String[] args) {
        Shape s = new Shape();
    }
}
